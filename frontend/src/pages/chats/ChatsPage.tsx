import { useEffect, useMemo, useState } from 'react';

import { PATHS } from 'app/router';
import { useUser } from "features/auth";
import {
    ChatContainer,
    ChatDto,
    ChatsList,
    fetchChatTitle,
} from 'features/domain/chat';
import { useLanguageConfig } from 'features/lang';
import { useWebsocket } from 'features/websocket';
import { UUID } from 'node:crypto';
import { useTranslation } from 'react-i18next';
import { useNavigate, useParams } from 'react-router-dom';

import { StretchedFlex } from 'components/containers';
import { ErrorLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';

export const ChatsPage = () => {
    const params = useParams<{ chatId: string | undefined }>();
    const chatId = params.chatId as UUID ?? undefined;

    const [activeChatId, setActiveChatId] = useState<UUID | undefined>(chatId);
    const [activeChat, setActiveChat] = useState<ChatDto | undefined>(
        undefined,
    );

    const { isLoading, isConnected } = useWebsocket();

    const navigate = useNavigate();

    const { t } = useTranslation();
    const { lang } = useLanguageConfig();
    const ns = 'chat.page.root';

    const { user } = useUser();
    const userId = user!.id;

    useEffect(() => {
        if (activeChatId) {
            navigate(PATHS.COMMUNICATIONS.CHATS.DETAIL(activeChatId));
        } else {
            navigate(PATHS.COMMUNICATIONS.CHATS.ROOT);
        }
    }, [activeChatId, navigate]);

    const activeChatTitle = useMemo(() => {
        if (!activeChat) {
            return undefined;
        }
        return fetchChatTitle(activeChat, userId, lang, t);
    }, [activeChat, lang, t, userId]);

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
                    t(`${ns}.title`),
                ]}
            />
            {isLoading && <LoadingLayout />}
            {!isLoading && !isConnected && (
                <ErrorLayout
                    error={500}
                    title={t(`${ns}.errors.connectionFailed`)}
                />
            )}
            {!isLoading && isConnected && (
                <StretchedFlex byWidth byHeight gap="middle">
                    <ChatsList
                        onChatSelect={(chat) => {
                            setActiveChat(chat);
                            setActiveChatId(chat.id);
                        }}
                        activeChat={activeChat}
                    />
                    <ChatContainer chat={activeChat} />
                </StretchedFlex>
            )}
        </StretchedFlex>
    );
};
