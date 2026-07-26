import { useQuery, type UseQueryResult } from '@tanstack/react-query';
import { userApi, UserDto, userKeysFactory } from 'features/domain/user';
import { CustomAxiosError } from 'features/errors';

export const useUserQuery = (
    userId: number | undefined,
): UseQueryResult<UserDto | undefined, CustomAxiosError> =>
    useQuery<UserDto | undefined, CustomAxiosError>({
        queryKey: userKeysFactory.user(userId),
        queryFn: async () => {
            if (!userId) {
                return undefined;
            }
            return userApi.get(userId);
        },
        enabled: !!userId,
    });
