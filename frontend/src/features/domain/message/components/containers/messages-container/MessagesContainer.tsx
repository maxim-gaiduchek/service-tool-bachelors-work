import React, { useCallback, useMemo, useRef } from 'react';

import { Spin } from 'antd';

import { LoadingLayout } from 'components/layout';

import { useUser } from 'features/auth';
import dayjs from 'features/dates';

import { ChatDto } from 'features/domain/chat';
import {
    getMessageKey,
    MessageDateBlock,
    MessageDateGroup,
    ScrollToBottomButton,
    UseChatMessagesResult,
    useChatScroll,
} from 'features/domain/message';

import styles from './MessagesContainer.module.scss';

interface MessagesContainerProps {
    chat: ChatDto;
    chatMessages: UseChatMessagesResult;
    readOnly?: boolean;
}

export const MessagesContainer: React.FC<MessagesContainerProps> = ({
    chat,
    chatMessages,
    readOnly = false,
}) => {
    const { user } = useUser();

    const containerRef = useRef<HTMLDivElement | null>(null);
    const contentRef = useRef<HTMLDivElement | null>(null);

    const {
        messages,
        groups,
        unreadMessageId,
        isLoading,
        hasOlder,
        hasNewer,
        isLoadingOlder,
        isLoadingNewer,
        loadOlder,
        loadNewer,
        jumpToLatest,
        actions,
    } = chatMessages;

    const firstMessage = messages.at(0);
    const lastMessage = messages.at(-1);

    const { isAtBottom, scrollToBottom } = useChatScroll({
        containerRef,
        contentRef,
        isReady: !isLoading,
        unreadMessageId,
        firstMessageKey: firstMessage && getMessageKey(firstMessage),
        lastMessageKey: lastMessage && getMessageKey(lastMessage),
        isLastMessageOwn: lastMessage?.sender.user.id === user?.id,
        hasOlder,
        hasNewer,
        isLoadingOlder,
        isLoadingNewer,
        loadOlder,
        loadNewer,
    });

    const chatCreatedDate = dayjs(chat.createdAt).format('YYYY-MM-DD');

    const groupsToShow = useMemo<MessageDateGroup[]>(() => {
        if (hasOlder || groups.some(({ date }) => date === chatCreatedDate)) {
            return groups;
        }
        return [{ date: chatCreatedDate, messages: [] }, ...groups];
    }, [chatCreatedDate, groups, hasOlder]);

    const handleScrollToBottom = useCallback(async () => {
        if (hasNewer) {
            await jumpToLatest();
            requestAnimationFrame(() => scrollToBottom());
            return;
        }
        scrollToBottom('smooth');
    }, [hasNewer, jumpToLatest, scrollToBottom]);

    if (isLoading) {
        return <LoadingLayout />;
    }

    return (
        <div className={styles.viewport}>
            <div ref={containerRef} className={styles.scroll}>
                <div ref={contentRef} className={styles.content}>
                    {isLoadingOlder && (
                        <Spin size="small" className={styles.spin} />
                    )}
                    {groupsToShow.map(({ date, messages: groupMessages }) => (
                        <MessageDateBlock
                            key={date}
                            date={date}
                            messages={groupMessages}
                            unreadMessageId={unreadMessageId}
                            chatCreated={!hasOlder && date === chatCreatedDate}
                            readOnly={readOnly}
                            actions={actions}
                        />
                    ))}
                    {isLoadingNewer && (
                        <Spin size="small" className={styles.spin} />
                    )}
                </div>
            </div>
            <ScrollToBottomButton
                visible={!isAtBottom}
                count={chat.unread}
                onClick={handleScrollToBottom}
                className={styles.scrollToBottom}
            />
        </div>
    );
};
