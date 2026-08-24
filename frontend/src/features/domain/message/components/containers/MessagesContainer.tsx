import React, { useCallback, useEffect, useRef } from 'react';

import { UUID } from 'node:crypto';
import { useTranslation } from 'react-i18next';

import { CenteredLayout, LoadingLayout } from 'components/layout';

import { useUser } from 'features/auth';
import { useMessagesSubscription } from 'features/websocket';

import { ChatDto } from 'features/domain/chat';
import {
    ChatMessage,
    SystemMessage,
    useChatMessages,
    useChatScroll,
} from 'features/domain/message';

import { MessagesViewport } from './messages-viewport';

interface MessagesContainerProps {
    chat: ChatDto | undefined;
    userMessagesQueue: ChatMessage[];
}

export const MessagesContainer: React.FC<MessagesContainerProps> = ({
    chat,
    userMessagesQueue,
}) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.container',
    });

    const { user } = useUser();
    const { id: userId } = user!;

    const containerRef = useRef<HTMLDivElement | null>(null);
    const initialScrollChatIdRef = useRef<UUID | undefined>(undefined);
    const previousQueueLengthRef = useRef(userMessagesQueue.length);

    const { id: chatId } = chat ?? {};

    const {
        groups,
        unreadMessageId,
        hasOlder,
        hasNewer,
        isLoading,
        isCurrentLoaded,
        isLoadingOlder,
        isLoadingNewer,
        addMessage,
        loadOlder,
        loadNewer,
        loadLatest,
    } = useChatMessages({
        chatId,
        userMessagesQueue,
    });

    const { isAtBottom, showScrollToBottom, scrollToBottom, scrollToUnread } =
        useChatScroll({
            containerRef,
            hasOlder,
            hasNewer,
            isLoadingOlder,
            isLoadingNewer,
            loadOlder,
            loadNewer,
        });

    const scrollToLatest = useCallback(async () => {
        if (hasNewer) {
            await loadLatest();
            requestAnimationFrame(() => {
                scrollToBottom('auto');
            });
            return;
        }

        requestAnimationFrame(() => {
            scrollToBottom('smooth');
        });
    }, [hasNewer, loadLatest, scrollToBottom]);

    useMessagesSubscription({
        key: `chats-${chatId}-users-${user?.id}-messages`,
        userId,
        onUpdate: (message) => {
            if (message.chat.id !== chatId || message.actionType !== 'SEND') {
                return;
            }

            addMessage(message);

            if (isAtBottom) {
                requestAnimationFrame(() => {
                    scrollToBottom('smooth');
                });
            }
        },
    });

    useEffect(() => {
        initialScrollChatIdRef.current = undefined;
    }, [chatId]);

    useEffect(() => {
        if (!chatId || !isCurrentLoaded || groups.length === 0) {
            return;
        }

        if (initialScrollChatIdRef.current === chatId) {
            return;
        }

        initialScrollChatIdRef.current = chatId;

        requestAnimationFrame(() => {
            if (unreadMessageId) {
                scrollToUnread(unreadMessageId);
            } else {
                scrollToBottom('auto');
            }
        });
    }, [
        chatId,
        groups.length,
        isCurrentLoaded,
        unreadMessageId,
        scrollToBottom,
        scrollToUnread,
    ]);

    useEffect(() => {
        if (userMessagesQueue.length <= previousQueueLengthRef.current) {
            previousQueueLengthRef.current = userMessagesQueue.length;
            return;
        }

        previousQueueLengthRef.current = userMessagesQueue.length;

        scrollToLatest();
    }, [userMessagesQueue.length, scrollToLatest]);

    if (!chatId) {
        return (
            <CenteredLayout>
                <SystemMessage>{t('chooseChat')}</SystemMessage>
            </CenteredLayout>
        );
    }
    if (isLoading || !isCurrentLoaded) {
        return <LoadingLayout />;
    }
    return (
        <MessagesViewport
            ref={containerRef}
            chat={chat}
            groups={groups}
            unreadMessageId={unreadMessageId}
            hasOlder={hasOlder}
            isLoadingOlder={isLoadingOlder}
            isLoadingNewer={isLoadingNewer}
            showScrollToBottom={showScrollToBottom}
            onScrollToBottom={scrollToLatest}
        />
    );
};
