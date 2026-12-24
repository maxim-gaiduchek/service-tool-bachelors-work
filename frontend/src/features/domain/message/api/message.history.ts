import type { UUID } from 'features/common';
import dayjs from 'features/dates';

import {
    ChatHistoryPage,
    ChatHistoryPageParam,
    messageApi,
    MessageDto,
} from 'features/domain/message';

export const CHAT_HISTORY_PAGE_SIZE = 20;

export const CURRENT_CHAT_HISTORY_PARAM: ChatHistoryPageParam = {
    historyType: 'CURRENT',
};

export const buildLatestChatHistoryParam = (): ChatHistoryPageParam => ({
    historyType: 'OLDER',
    offset: dayjs().add(1, 'day').toISOString(),
    latest: true,
});

export const buildMessageNeighbourhoodParam = (
    message: MessageDto,
): ChatHistoryPageParam => ({
    historyType: 'OLDER',
    offset: dayjs(message.processedAt).add(1, 'millisecond').toISOString(),
});

export const fetchChatHistoryPage = async (
    chatId: UUID,
    { historyType, offset, latest = false }: ChatHistoryPageParam,
): Promise<ChatHistoryPage> => {
    const receivedAt = Date.now();
    const messages = (
        await messageApi.getChatHistory(chatId, historyType, offset)
    ).map((message) => ({ ...message, receivedAt }));
    const isFull = messages.length === CHAT_HISTORY_PAGE_SIZE;
    const offsets = {
        olderOffset: messages.at(0)?.processedAt,
        newerOffset: messages.at(-1)?.processedAt,
    };

    if (historyType === 'CURRENT') {
        const firstUnreadIndex = messages.findIndex(({ seen }) => !seen);
        const readCount =
            firstUnreadIndex === -1 ? messages.length : firstUnreadIndex;
        return {
            messages,
            ...offsets,
            hasOlder: readCount === CHAT_HISTORY_PAGE_SIZE,
            hasNewer: messages.length - readCount === CHAT_HISTORY_PAGE_SIZE,
            unreadMessageId:
                firstUnreadIndex === -1
                    ? undefined
                    : messages[firstUnreadIndex].id,
        };
    }
    if (historyType === 'OLDER') {
        return { messages, ...offsets, hasOlder: isFull, hasNewer: !latest };
    }
    return { messages, ...offsets, hasOlder: true, hasNewer: isFull };
};
