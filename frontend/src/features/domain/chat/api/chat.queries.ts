import { useQuery, type UseQueryResult } from '@tanstack/react-query';
import { ChatDto } from 'features/domain/chat';
import { CustomAxiosError } from 'features/errors';

import { chatApi } from './chat.api';
import { chatKeysFactory } from './chat.keys';

export const useUserChatsQuery = (
    userId: number,
): UseQueryResult<ChatDto[], CustomAxiosError> =>
    useQuery({
        queryKey: chatKeysFactory.userChats(userId),
        queryFn: () => chatApi.getUserChats(userId),
        staleTime: 0,
        refetchOnMount: true,
        refetchOnWindowFocus: true,
    });

export const useServiceRequestChatQuery = (
    serviceRequestId: number,
    retry = false,
    silent = true,
): UseQueryResult<ChatDto, CustomAxiosError> =>
    useQuery({
        queryKey: chatKeysFactory.serviceRequestChat(serviceRequestId),
        queryFn: () => chatApi.getServiceRequestChat(serviceRequestId),
        retry,
        meta: {
            silent,
        },
    });
