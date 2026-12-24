import {
    type MutationMeta,
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';

import { useUser } from 'features/auth';
import type { UUID } from 'features/common';
import { CustomAxiosError } from 'features/errors';

import { ChatDto, CreateChatDto, UpdateChatDto } from 'features/domain/chat';

import { chatApi } from './chat.api';
import { upsertUserChat } from './chat.cache';

export const useChatCreateMutation = (
    meta?: MutationMeta,
): UseMutationResult<ChatDto, CustomAxiosError, CreateChatDto> => {
    const queryClient = useQueryClient();
    const { user } = useUser();
    return useMutation({
        meta,
        mutationFn: chatApi.create,
        onSuccess: (chat) => {
            if (user) {
                upsertUserChat(queryClient, user.id, chat);
            }
        },
    });
};

export const useChatUpdateMutation = (
    id: UUID,
    meta?: MutationMeta,
): UseMutationResult<ChatDto, CustomAxiosError, UpdateChatDto> => {
    const queryClient = useQueryClient();
    const { user } = useUser();
    return useMutation({
        meta,
        mutationFn: (dto: UpdateChatDto) => chatApi.update(id, dto),
        onSuccess: (chat) => {
            if (user) {
                upsertUserChat(queryClient, user.id, chat);
            }
        },
    });
};
