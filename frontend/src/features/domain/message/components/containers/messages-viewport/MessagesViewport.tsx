import { forwardRef, useMemo } from 'react';

import { Spin } from 'antd';
import { UUID } from 'node:crypto';

import { ScrollableFlex } from 'components/containers';

import dayjs from 'features/dates';

import { ChatDto } from 'features/domain/chat';
import {
    MessageDateBlock,
    MessageDateGroup,
    NewChatCreatedMessage,
    ScrollToBottomButton,
} from 'features/domain/message';

import styles from './MessagesViewport.module.scss';

interface MessagesViewportProps {
    chat: ChatDto | undefined;
    groups: MessageDateGroup[];

    unreadMessageId?: UUID;

    hasOlder: boolean;

    isLoadingOlder: boolean;
    isLoadingNewer: boolean;

    showScrollToBottom: boolean;

    onScrollToBottom: () => void;
}

export const MessagesViewport = forwardRef<
    HTMLDivElement,
    MessagesViewportProps
>(
    (
        {
            chat,
            groups,
            unreadMessageId,
            hasOlder,
            isLoadingOlder,
            isLoadingNewer,
            showScrollToBottom,
            onScrollToBottom,
        },
        ref,
    ) => {
        const groupsWithChatCreated = useMemo(() => {
            if (hasOlder || !chat?.createdAt) {
                return groups;
            }

            const chatCreatedDate = dayjs(chat.createdAt).format('YYYY-MM-DD');

            const hasCreatedDateGroup = groups.some(
                (group) => group.date === chatCreatedDate,
            );

            if (hasCreatedDateGroup) {
                return groups;
            }

            return [
                ...groups,
                {
                    date: chatCreatedDate,
                    messages: [],
                },
            ].sort((a, b) => a.date.localeCompare(b.date));
        }, [chat, groups, hasOlder]);

        return (
            <div className={styles.viewport}>
                <ScrollableFlex ref={ref} vertical>
                    {isLoadingOlder && <Spin size="small" />}

                    {groupsWithChatCreated.map((group) => {
                        const isChatCreatedDate =
                            !hasOlder &&
                            chat?.createdAt &&
                            group.date ===
                                dayjs(chat.createdAt).format('YYYY-MM-DD');

                        return (
                            <MessageDateBlock
                                key={group.date}
                                date={group.date}
                                preChildren={
                                    isChatCreatedDate && (
                                        <NewChatCreatedMessage />
                                    )
                                }
                                messages={group.messages}
                                unreadMessageId={unreadMessageId}
                            />
                        );
                    })}

                    {isLoadingNewer && <Spin size="small" />}
                </ScrollableFlex>

                <div className={styles.scrollToBottomButton}>
                    <ScrollToBottomButton
                        visible={showScrollToBottom}
                        onClick={onScrollToBottom}
                    />
                </div>
            </div>
        );
    },
);
