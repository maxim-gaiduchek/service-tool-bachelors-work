import React, { useCallback, useEffect, useState } from 'react';

import { PATHS } from 'app/router';
import {
    ChatContainer,
    ChatDto,
    ChatsList,
    useChatTitle,
} from 'features/domain/chat';
import { useWebsocket } from 'features/websocket';
import { UUID } from 'node:crypto';
import { useTranslation } from 'react-i18next';
import { useNavigate, useParams } from 'react-router-dom';

import { StretchedFlex } from 'components/containers';
import { ErrorLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';
import { PageHeader } from 'components/text';

export const ChatsPage: React.FC = () => {
    const { chatId: chatIdParam } = useParams<{
        chatId: string | undefined;
    }>();

    const activeChatId = chatIdParam as UUID | undefined;
    const [activeChat, setActiveChat] = useState<ChatDto | undefined>(
        undefined,
    );

    const { isLoading, isConnected } = useWebsocket();

    const navigate = useNavigate();

    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root',
    });

    const activeChatTitle = useChatTitle(activeChat);

    const handleOnChatSelect = useCallback(
        (chat: ChatDto | undefined) => {
            setActiveChat(chat);
            if (chat) {
                navigate(PATHS.COMMUNICATIONS.CHATS.DETAIL(chat.id));
            } else {
                navigate(PATHS.COMMUNICATIONS.CHATS.ROOT);
            }
        },
        [navigate],
    );

    useEffect(() => {
        if (activeChatId) {
            return;
        }
        setActiveChat(undefined);
    }, [activeChatId]);

    return (
        <StretchedFlex
            byWidth
            byHeight
            vertical
            gap="large"
            style={{ padding: 24 }}
        >
            <DocumentTitle
                path={[
                    ...(activeChatTitle ? [activeChatTitle] : []),
                    t('title'),
                ]}
            />

            {isLoading && <LoadingLayout />}

            {!isLoading && !isConnected && (
                <ErrorLayout error={500} title={t('errors.connectionFailed')} />
            )}

            {!isLoading && isConnected && (
                <StretchedFlex byWidth byHeight gap="middle">
                    <StretchedFlex
                        vertical
                        byHeight
                        style={{ width: '30%' }}
                        gap="large"
                    >
                        <PageHeader
                            title={t('title')}
                            path
                            extraPath={
                                activeChatTitle
                                    ? [
                                          {
                                              path: activeChatTitle,
                                          },
                                      ]
                                    : undefined
                            }
                        />

                        <ChatsList
                            activeChatId={activeChatId}
                            onChatSelect={handleOnChatSelect}
                        />
                    </StretchedFlex>
                    <ChatContainer chat={activeChat} />
                </StretchedFlex>
            )}
        </StretchedFlex>
    );
};
