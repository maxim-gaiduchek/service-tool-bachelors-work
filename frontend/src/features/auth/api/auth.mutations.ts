import { useMutation, type UseMutationResult } from '@tanstack/react-query';

import { authApi, JwtTokensDto, UserCredentialsDto } from 'features/auth';
import type { CustomAxiosError } from 'features/errors';

export const useLoginMutation = (): UseMutationResult<
    JwtTokensDto,
    CustomAxiosError,
    UserCredentialsDto
> =>
    useMutation({
        mutationFn: authApi.login,
        meta: {
            silent: true,
        },
    });

export const useLogoutMutation = (): UseMutationResult<
    void,
    CustomAxiosError,
    void
> =>
    useMutation({
        mutationFn: authApi.logout,
    });

export const useRefreshMutation = (): UseMutationResult<
    JwtTokensDto,
    CustomAxiosError,
    void
> =>
    useMutation({
        mutationFn: authApi.refresh,
        meta: {
            silent: true,
        },
    });
