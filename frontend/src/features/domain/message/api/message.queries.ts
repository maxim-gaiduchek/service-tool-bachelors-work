import {
    useInfiniteQuery,
    type UseInfiniteQueryResult,
} from '@tanstack/react-query';

import type { UUID } from 'features/common';
import { CustomAxiosError } from 'features/errors';

import { ChatHistoryPageParam } from 'features/domain/message';

import { ChatHistoryData } from './message.cache';
import {
    CURRENT_CHAT_HISTORY_PARAM,
    fetchChatHistoryPage,
} from './message.history';
import { messageKeysFactory } from './message.keys';

export const useChatHistoryQuery = (
    chatId: UUID,
): UseInfiniteQueryResult<ChatHistoryData, CustomAxiosError> =>
    useInfiniteQuery({
        queryKey: messageKeysFactory.chatHistory(chatId),
        placeholderData: undefined,
        queryFn: ({ pageParam }) => fetchChatHistoryPage(chatId, pageParam),
        initialPageParam: CURRENT_CHAT_HISTORY_PARAM,
        getPreviousPageParam: ({
            hasOlder,
            olderOffset,
        }): ChatHistoryPageParam | undefined =>
            hasOlder && olderOffset
                ? { historyType: 'OLDER', offset: olderOffset }
                : undefined,
        getNextPageParam: ({
            hasNewer,
            newerOffset,
        }): ChatHistoryPageParam | undefined =>
            hasNewer && newerOffset
                ? { historyType: 'NEWER', offset: newerOffset }
                : undefined,
        staleTime: Infinity,
        gcTime: 0,
        refetchOnWindowFocus: false,
        refetchOnReconnect: false,
    });
