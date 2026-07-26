import {
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';
import { UpdateEntity } from 'features/common';
import { contactPersonKeysFactory } from 'features/domain/contact-person';
import {
    userApi,
    UserDto,
    userKeysFactory,
    UserRoleChangeDto,
    UserSettingsDto,
} from 'features/domain/user';
import { workerKeysFactory } from 'features/domain/worker';
import { CustomAxiosError } from 'features/errors';

export const useUserUpdateCurrentRoleMutation = (): UseMutationResult<
    UserDto,
    CustomAxiosError,
    UserRoleChangeDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: userApi.updateCurrentRole,
        onSuccess: (updatedUser) => {
            queryClient.setQueryData(
                userKeysFactory.user(updatedUser.id),
                updatedUser,
            );
        },
    });
};

export const useUserSettingsMutation = (): UseMutationResult<
    UserDto,
    CustomAxiosError,
    UpdateEntity<UserSettingsDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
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
        },
    });
};
