import {
    type MutationMeta,
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';

import { UpdateEntity } from 'features/common';
import { CustomAxiosError } from 'features/errors';

import { contactPersonKeysFactory } from 'features/domain/contact-person';
import { historyKeysFactory } from 'features/domain/history';
import {
    userApi,
    UserDto,
    userKeysFactory,
    UserRoleChangeDto,
    UserSettingsDto,
} from 'features/domain/user';
import { workerKeysFactory } from 'features/domain/worker';

export const useUserUpdateCurrentRoleMutation = (
    meta?: MutationMeta,
): UseMutationResult<UserDto, CustomAxiosError, UserRoleChangeDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: userApi.updateCurrentRole,
        onSuccess: (updatedUser) => {
            queryClient.setQueryData(
                userKeysFactory.user(updatedUser.id),
                updatedUser,
            );
        },
    });
};

export const useUserSettingsMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    UserDto,
    CustomAxiosError,
    UpdateEntity<UserSettingsDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: userApi.updateSettings,
        onSuccess: (updatedUser) => {
            queryClient.setQueryData(
                userKeysFactory.user(updatedUser.id),
                updatedUser,
            );
            queryClient.invalidateQueries({
                queryKey: workerKeysFactory.worker(updatedUser.id),
            });
            queryClient.invalidateQueries({
                queryKey: contactPersonKeysFactory.contactPerson(
                    updatedUser.id,
                ),
            });
            queryClient.invalidateQueries({
                queryKey: workerKeysFactory.all(),
            });
            queryClient.invalidateQueries({
                queryKey: contactPersonKeysFactory.all(),
            });
            queryClient.invalidateQueries({
                queryKey: historyKeysFactory.all(),
            });
        },
    });
};
