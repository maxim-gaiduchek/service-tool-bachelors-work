import { useQuery, type UseQueryResult } from '@tanstack/react-query';
import { ChatHistoryType } from 'features/domain/chat';
import { MessageDto } from 'features/domain/message';
import { CustomAxiosError } from 'features/errors';
import { UUID } from 'node:crypto';

import { messageApi } from './message.api';
import { messageKeysFactory } from './message.keys';

export const useChatHistoryQuery = (
    chatId: UUID,
    historyType: ChatHistoryType,
    offset?: string,
    enabled = true,
): UseQueryResult<MessageDto[], CustomAxiosError> =>
    useQuery({
        queryKey: messageKeysFactory.chatHistory(chatId, historyType, offset),
        queryFn: () => messageApi.getChatHistory(chatId, historyType, offset),
        enabled,
    });
