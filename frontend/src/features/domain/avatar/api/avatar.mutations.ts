import {
    type MutationMeta,
    useMutation,
    useQueryClient,
} from '@tanstack/react-query';

import { CustomAxiosError } from 'features/errors';

import { avatarApi } from 'features/domain/avatar';
import {
    AvatarDto,
    CreateAvatarDto,
    DeleteAvatarDto,
} from 'features/domain/avatar/dto';
import { userKeysFactory } from 'features/domain/user';

export const useAvatarCreateMutation = (meta?: MutationMeta) => {
    const queryClient = useQueryClient();
    return useMutation<AvatarDto, CustomAxiosError, CreateAvatarDto>({
        meta,
        mutationFn: avatarApi.create,
        onSuccess: (_, { userId }) => {
            queryClient.invalidateQueries({
                queryKey: userKeysFactory.user(userId),
            });
        },
    });
};

export const useAvatarDeleteMutation = (meta?: MutationMeta) => {
    const queryClient = useQueryClient();
    return useMutation<AvatarDto, CustomAxiosError, DeleteAvatarDto>({
        meta,
        mutationFn: avatarApi.delete,
        onSuccess: (_, { userId }) => {
            queryClient.invalidateQueries({
                queryKey: userKeysFactory.user(userId),
            });
        },
    });
};
