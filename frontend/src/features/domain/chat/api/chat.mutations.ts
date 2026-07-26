import {
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';
import { ChatDto, CreateServiceRequestChat } from 'features/domain/chat';
import { CustomAxiosError } from 'features/errors';

import { chatApi } from './chat.api';
import { chatKeysFactory } from './chat.keys';

const updateCache = (
    queryClient: ReturnType<typeof useQueryClient>,
    chat: ChatDto,
) => {
    queryClient.setQueryData(chatKeysFactory.chat(chat.id), chat);
    queryClient.invalidateQueries({
        queryKey: chatKeysFactory.all(),
    });
};

export const useServiceRequestChatCreateMutation = (): UseMutationResult<
    ChatDto,
    CustomAxiosError,
    CreateServiceRequestChat
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: chatApi.createServiceRequestChat,
        onSuccess: (chat) => {
            updateCache(queryClient, chat);
        },
    });
};
