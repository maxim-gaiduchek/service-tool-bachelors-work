import React, { useCallback, useEffect, useRef, useState } from 'react';

import { Flex } from 'antd';
import { useUser } from 'features/auth';
import { MessageDto } from 'features/domain/message';
import { useMessagesSubscription } from 'features/websocket';
import { UUID } from 'node:crypto';
import { useTranslation } from 'react-i18next';

import { ScrollableFlex } from 'components/containers';
import { CenteredLayout } from 'components/layout';

import { ChatSystemMessage } from './ChatSystemMessage';
import { MessagesLoader } from './MessagesLoader';

type AppendedMessageSource = 'REMOTE' | 'LOCAL';

interface AppendedMessageEvent {
    message: MessageDto;
    source: AppendedMessageSource;
}

interface MessagesContainerProps {
    chatId: UUID | undefined;
    newUserMessage: MessageDto | undefined;
}

export const MessagesContainer: React.FC<MessagesContainerProps> = ({
    chatId,
    newUserMessage,
}) => {
    const { user } = useUser();
    const { id: userId } = user!;

    const scrollRootRef = useRef<HTMLDivElement | null>(null);
    const initialScrollDoneRef = useRef(false);

    const [appendedEvent, setAppendedEvent] = useState<
        AppendedMessageEvent | undefined
    >(undefined);

    const { t } = useTranslation();
    const ns = 'chat.page.root.message.container';

    useEffect(() => {
        initialScrollDoneRef.current = false;
        setAppendedEvent(undefined);
    }, [chatId]);

    const handleInitialAnchorReady = useCallback(
        (element: HTMLElement | null) => {
            if (
                !element ||
                !scrollRootRef.current ||
                initialScrollDoneRef.current
            ) {
                return;
            }

            const root = scrollRootRef.current;
            const rootRect = root.getBoundingClientRect();
            const elementRect = element.getBoundingClientRect();

            const nextScrollTop =
                root.scrollTop + (elementRect.top - rootRect.top) - 24;

            root.scrollTo({
                top: Math.max(0, nextScrollTop),
                behavior: 'auto',
            });

            initialScrollDoneRef.current = true;
        },
        [],
    );

    useMessagesSubscription({
        key: `chats-${chatId}-users-${userId}-messages`,
        userId,
        onUpdate: (message) => {
            if (message.chat?.id !== chatId) {
                return;
            }
            // figure out how to delete and create new message consequently
            if (!message || message.sender.user.id === userId) {
                return;
            }
            setAppendedEvent({
                message,
                source: 'REMOTE',
            });
        },
    });

    useEffect(() => {
        if (!newUserMessage) {
            return;
        }
        setAppendedEvent({
            message: newUserMessage,
            source: 'LOCAL',
        });
    }, [newUserMessage]);

    return (
        <ScrollableFlex
            ref={scrollRootRef}
            vertical
            style={{
                width: '100%',
                height: chatId ? undefined : '100%',
                flex: chatId ? '1 1 0' : undefined,
            }}
        >
            <Flex
                vertical
                style={{
                    width: '100%',
                    height: chatId ? undefined : '100%',
                    justifyContent: 'flex-end',
                    boxSizing: 'border-box',
                    padding: 12,
                }}
            >
                {chatId && (
                    <MessagesLoader
                        chatId={chatId}
                        rootRef={scrollRootRef}
                        onInitialAnchorReady={handleInitialAnchorReady}
                        appendedEvent={appendedEvent}
                    />
                )}

                {!chatId && (
                    <CenteredLayout>
                        <ChatSystemMessage>
                            {t(`${ns}.chooseChat`)}
                        </ChatSystemMessage>
                    </CenteredLayout>
                )}
            </Flex>
        </ScrollableFlex>
    );
};
