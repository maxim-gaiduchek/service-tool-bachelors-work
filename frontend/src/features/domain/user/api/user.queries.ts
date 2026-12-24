import { useQuery, type UseQueryResult } from '@tanstack/react-query';

import { CustomAxiosError } from 'features/errors';

import { userApi, UserDto, userKeysFactory } from 'features/domain/user';

export const useUserQuery = (
    userId: number | undefined,
): UseQueryResult<UserDto | undefined, CustomAxiosError> =>
    useQuery<UserDto | undefined, CustomAxiosError>({
        queryKey: userKeysFactory.user(userId),
        placeholderData: undefined,
        queryFn: async () => {
            if (!userId) {
                return undefined;
            }
            return userApi.get(userId);
        },
        enabled: !!userId,
    });
