import React, { PropsWithChildren, useMemo } from 'react';

import { UserDto, useUserQuery } from 'features/domain/user';
import { CustomAxiosError } from 'features/errors';

import { createContext } from 'utils/create-context';

interface UserProviderProps {
    userId: number | undefined;
}

interface UseUserResult {
    user: UserDto | undefined;
    isLoading: boolean;
    initLoading: boolean;
    isError: boolean;
    failureReason: CustomAxiosError | null;
}

const [useUser, Provider] = createContext<UseUserResult>({
    contextDebugName: 'useUser',
});

export const UserProvider: React.FC<PropsWithChildren & UserProviderProps> = ({
    children,
    userId,
}) => {
    const {
        data: user,
        isPending,
        isFetching,
        isError,
        failureReason,
    } = useUserQuery(userId);

    const value = useMemo<UseUserResult>(() => {
        if (!userId) {
            return {
                user: undefined,
                isLoading: false,
                initLoading: false,
                isError: false,
                failureReason: null,
            };
        }

        const loading = isPending || isFetching;

        return {
            user,
            isLoading: loading,
            initLoading: !user && loading,
            isError: !user && isError,
            failureReason: failureReason ?? null,
        };
    }, [userId, user, isPending, isFetching, isError, failureReason]);

    return <Provider value={value}>{children}</Provider>;
};

export { useUser };
