import React, {
    type PropsWithChildren,
    useCallback,
    useEffect,
    useMemo,
    useRef,
    useState,
} from 'react';

import { useQueryClient } from '@tanstack/react-query';
import { setUpAccessToken, setUpTokenType } from 'features/api';
import {
    setRefreshFunction,
    TokenType,
    useLoginMutation,
    useLogoutMutation,
    UserCredentialsDto,
    useRefreshMutation,
    UserProvider,
} from 'features/auth';

import { createContext } from 'utils/create-context';

interface UseAuthenticationResult {
    tokenType?: TokenType;
    accessToken?: string;
    userId?: number;

    isInitLoading: boolean;
    authenticated: boolean;

    login: (credentials: UserCredentialsDto) => Promise<void>;
    logout: () => Promise<void>;
    refresh: () => Promise<void>;
}

interface AuthSessionState {
    tokenType?: TokenType;
    accessToken?: string;
    userId?: number;
}

const [useAuthentication, AuthProvider] =
    createContext<UseAuthenticationResult>({
        contextDebugName: 'useAuthentication',
    });

const emptySession: AuthSessionState = {
    tokenType: undefined,
    accessToken: undefined,
    userId: undefined,
};

export const AuthenticationProvider: React.FC<PropsWithChildren> = ({
    children,
}) => {
    const [session, setSession] = useState<AuthSessionState>(emptySession);
    const [initLoading, setInitLoading] = useState(true);

    const loginMutation = useLoginMutation();
    const logoutMutation = useLogoutMutation();
    const refreshMutation = useRefreshMutation();

    const queryClient = useQueryClient();

    const authOperationIdRef = useRef(0);
    const mountedRef = useRef(true);

    const applySessionIfLatest = useCallback(
        (operationId: number, nextSession: AuthSessionState) => {
            if (!mountedRef.current) {
                return;
            }
            if (authOperationIdRef.current !== operationId) {
                return;
            }
            setSession(nextSession);
        },
        [],
    );

    const clearSessionIfLatest = useCallback((operationId: number) => {
        if (!mountedRef.current) {
            return;
        }
        if (authOperationIdRef.current !== operationId) {
            return;
        }
        setSession(emptySession);
    }, []);

    const login = useCallback(
        async (credentials: UserCredentialsDto) => {
            const operationId = authOperationIdRef.current + 1;
            authOperationIdRef.current += 1;
            try {
                const tokensDto = await loginMutation.mutateAsync(credentials);
                queryClient.clear();
                applySessionIfLatest(operationId, {
                    tokenType: tokensDto.type,
                    accessToken: tokensDto.accessToken,
                    userId: tokensDto.userId,
                });
            } catch (error) {
                clearSessionIfLatest(operationId);
                throw error;
            }
        },
        [
            loginMutation,
            queryClient,
            applySessionIfLatest,
            clearSessionIfLatest,
        ],
    );

    const logout = useCallback(async () => {
        const operationId = authOperationIdRef.current + 1;
        authOperationIdRef.current += 1;
        try {
            await logoutMutation.mutateAsync();
        } finally {
            clearSessionIfLatest(operationId);
            queryClient.clear();
        }
    }, [logoutMutation, clearSessionIfLatest, queryClient]);

    const refresh = useCallback(async () => {
        const operationId = authOperationIdRef.current + 1;
        authOperationIdRef.current += 1;
        try {
            const tokensDto = await refreshMutation.mutateAsync();
            applySessionIfLatest(operationId, {
                tokenType: tokensDto.type,
                accessToken: tokensDto.accessToken,
                userId: tokensDto.userId,
            });
        } catch (error) {
            clearSessionIfLatest(operationId);
            throw error;
        }
    }, [refreshMutation, applySessionIfLatest, clearSessionIfLatest]);

    const value = useMemo<UseAuthenticationResult>(
        () => ({
            tokenType: session.tokenType,
            accessToken: session.accessToken,
            userId: session.userId,

            isInitLoading: initLoading,
            authenticated: !!session.accessToken && !!session.userId,

            login,
            logout,
            refresh,
        }),
        [
            session.tokenType,
            session.accessToken,
            session.userId,
            initLoading,
            login,
            logout,
            refresh,
        ],
    );

    useEffect(() => {
        mountedRef.current = true;
        return () => {
            mountedRef.current = false;
        };
    }, []);

    useEffect(() => {
        // eslint-disable-next-line react-hooks/exhaustive-deps
        void refresh()
            .catch(() => undefined)
            .finally(() => {
                if (mountedRef.current) {
                    setInitLoading(false);
                }
            });
    }, []);

    useEffect(() => {
        setUpTokenType(session.tokenType);
        setUpAccessToken(session.accessToken);
    }, [session.tokenType, session.accessToken]);

    useEffect(() => {
        setRefreshFunction(refresh);
    }, [refresh]);

    return (
        <AuthProvider value={value}>
            <UserProvider userId={session.userId}>{children}</UserProvider>
        </AuthProvider>
    );
};

export { useAuthentication };
