import React, { RefObject, useMemo } from 'react';

import dayjs from 'dayjs';
import { MessageDto } from 'features/domain/message';
import { UUID } from 'node:crypto';
import { useTranslation } from 'react-i18next';

import { ChatDateSeparator } from './ChatDateSeparator';
import { ChatSystemMessage } from './ChatSystemMessage';
import { MessageItem } from './MessageItem';

interface MessagesDisplayProps {
    messages: MessageDto[];
    firstUnseenMessageId: UUID | undefined;
    newMessagesDividerRef?: RefObject<HTMLDivElement | null>;
}

interface MessageDayGroup {
    key: string;
    date: string;
    items: Array<
        | {
              type: 'message';
              message: MessageDto;
          }
        | {
              type: 'divider';
          }
    >;
}

const getDayKey = (value: string): string => dayjs(value).format('YYYY-MM-DD');

export const MessagesDisplay: React.FC<MessagesDisplayProps> = ({
    messages,
    firstUnseenMessageId,
    newMessagesDividerRef,
}) => {
    const { t } = useTranslation();
    const ns = 'chat.page.root.message.container';

    const groups = useMemo<MessageDayGroup[]>(() => {
        const result: MessageDayGroup[] = [];

        messages.forEach((message) => {
            const dayKey = getDayKey(message.createdAt);
            const lastGroup = result[result.length - 1];

            if (!lastGroup || lastGroup.key !== dayKey) {
                result.push({
                    key: dayKey,
                    date: message.createdAt,
                    items: [],
                });
            }

            const currentGroup = result[result.length - 1];

            if (firstUnseenMessageId && message.id === firstUnseenMessageId) {
                currentGroup.items.push({ type: 'divider' });
            }

            currentGroup.items.push({
                type: 'message',
                message,
            });
        });

        return result;
    }, [messages, firstUnseenMessageId]);

    return (
        <>
            {groups.map((group) => (
                <div
                    key={group.key}
                    style={{
                        position: 'relative',
                        width: '100%',
                    }}
                >
                    <ChatDateSeparator date={group.date} />

                    {group.items.map((item, index) => {
                        if (item.type === 'divider') {
                            return (
                                <ChatSystemMessage
                                    key={`${group.key}-divider-${index}`}
                                    ref={newMessagesDividerRef}
                                    divider
                                >
                                    {t(`${ns}.newMessages`)}
                                </ChatSystemMessage>
                            );
                        }

                        return (
                            <div
                                key={item.message.id}
                                data-message-id={item.message.id}
                            >
                                <MessageItem message={item.message} />
                            </div>
                        );
                    })}
                </div>
            ))}
        </>
    );
};
