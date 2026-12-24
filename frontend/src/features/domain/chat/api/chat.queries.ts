import { useQuery, type UseQueryResult } from '@tanstack/react-query';

import { useUser } from 'features/auth';
import { CustomAxiosError } from 'features/errors';

import { ChatDto } from 'features/domain/chat';

import { chatApi } from './chat.api';
import { chatKeysFactory } from './chat.keys';

export const useUserChatsQuery = (): UseQueryResult<
    ChatDto[],
    CustomAxiosError
> => {
    const { user } = useUser();
    const userId = user?.id;
    return useQuery({
        queryKey: chatKeysFactory.userChats(userId),
        queryFn: () => chatApi.getUserChats(userId!),
        enabled: userId !== undefined,
    });
};

export const useServiceRequestChatQuery = (
    serviceRequestId: number,
): UseQueryResult<ChatDto, CustomAxiosError> =>
    useQuery({
        queryKey: chatKeysFactory.serviceRequestChat(serviceRequestId),
        placeholderData: undefined,
        queryFn: () => chatApi.getServiceRequestChat(serviceRequestId),
        retry: false,
        meta: {
            silent: true,
        },
    });
