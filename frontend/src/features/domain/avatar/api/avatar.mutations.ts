import { useMutation, useQueryClient } from '@tanstack/react-query';
import { avatarApi } from 'features/domain/avatar';
import {
    AvatarDto,
    CreateAvatarDto,
    DeleteAvatarDto,
} from 'features/domain/avatar/dto';
import { userKeysFactory } from 'features/domain/user';
import { CustomAxiosError } from 'features/errors';

export const useAvatarCreateMutation = () => {
    const queryClient = useQueryClient();
    return useMutation<AvatarDto, CustomAxiosError, CreateAvatarDto>({
        mutationFn: avatarApi.create,
        onSuccess: (_, { userId }) => {
            queryClient.invalidateQueries({
                queryKey: userKeysFactory.user(userId),
            });
        },
    });
};

export const useAvatarDeleteMutation = () => {
    const queryClient = useQueryClient();
    return useMutation<AvatarDto, CustomAxiosError, DeleteAvatarDto>({
        mutationFn: avatarApi.delete,
        onSuccess: (_, { userId }) => {
            queryClient.invalidateQueries({
                queryKey: userKeysFactory.user(userId),
            });
        },
    });
};
