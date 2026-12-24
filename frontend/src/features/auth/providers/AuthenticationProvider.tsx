import React, {
    type PropsWithChildren,
    useCallback,
    useEffect,
    useMemo,
    useRef,
    useState,
} from 'react';

import { useQueryClient } from '@tanstack/react-query';

import { createContext } from 'utils/create-context';

import { setUpAccessToken, setUpTokenType } from 'features/api';
import {
    setRefreshFunction,
    setTokenStatus,
    TokenType,
    useLoginMutation,
    useLogoutMutation,
    UserCredentialsDto,
    useRefreshMutation,
    UserProvider,
} from 'features/auth';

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

    const { mutateAsync: loginAsync } = useLoginMutation();
    const { mutateAsync: logoutAsync } = useLogoutMutation();
    const { mutateAsync: refreshAsync } = useRefreshMutation();

    const queryClient = useQueryClient();

    const authOperationIdRef = useRef(0);
    const mountedRef = useRef(true);
    const refreshOperationRef = useRef<Promise<void> | null>(null);

    const applySessionIfLatest = useCallback(
        (operationId: number, nextSession: AuthSessionState) => {
            if (
                !mountedRef.current ||
                authOperationIdRef.current !== operationId
            ) {
                return;
            }
            setUpTokenType(nextSession.tokenType);
            setUpAccessToken(nextSession.accessToken);
            setTokenStatus('valid');
            setSession(nextSession);
        },
        [],
    );

    const clearSessionIfLatest = useCallback((operationId: number) => {
        if (!mountedRef.current || authOperationIdRef.current !== operationId) {
            return;
        }
        setUpTokenType(undefined);
        setUpAccessToken(undefined);
        setTokenStatus('invalid');
        setSession(emptySession);
    }, []);

    const login = useCallback(
        async (credentials: UserCredentialsDto) => {
            const operationId = authOperationIdRef.current + 1;
            authOperationIdRef.current += 1;
            try {
                const tokensDto = await loginAsync(credentials);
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
        [loginAsync, queryClient, applySessionIfLatest, clearSessionIfLatest],
    );

    const logout = useCallback(async () => {
        const operationId = authOperationIdRef.current + 1;
        authOperationIdRef.current += 1;
        try {
            await logoutAsync();
        } finally {
            clearSessionIfLatest(operationId);
            queryClient.clear();
        }
    }, [logoutAsync, clearSessionIfLatest, queryClient]);

    const refresh = useCallback((): Promise<void> => {
        if (refreshOperationRef.current) {
            return refreshOperationRef.current;
        }
        const operationId = authOperationIdRef.current + 1;
        authOperationIdRef.current += 1;
        const operation = (async () => {
            try {
                const tokensDto = await refreshAsync();
                applySessionIfLatest(operationId, {
                    tokenType: tokensDto.type,
                    accessToken: tokensDto.accessToken,
                    userId: tokensDto.userId,
                });
            } catch (error) {
                clearSessionIfLatest(operationId);
                throw error;
            }
        })();
        refreshOperationRef.current = operation;
        operation.then(
            () => {
                if (refreshOperationRef.current === operation) {
                    refreshOperationRef.current = null;
                }
            },
            () => {
                if (refreshOperationRef.current === operation) {
                    refreshOperationRef.current = null;
                }
            },
        );
        return operation;
    }, [refreshAsync, applySessionIfLatest, clearSessionIfLatest]);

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
        refresh()
            .catch(() => undefined)
            .finally(() => {
                if (mountedRef.current) {
                    setInitLoading(false);
                }
            });
    }, [refresh]);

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
