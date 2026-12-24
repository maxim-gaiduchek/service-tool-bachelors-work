import { csrfClient, securityClient } from 'features/api';
import { JwtTokensDto, UserCredentialsDto } from 'features/auth';

export const authApi = {
    login: async (credentials: UserCredentialsDto) => {
        const { data } = await securityClient.post<JwtTokensDto>(
            '/auth/login',
            credentials,
        );
        return data;
    },

    logout: async () => {
        await securityClient.post('/auth/logout');
    },

    refresh: async () => {
        const { data } = await securityClient.post<JwtTokensDto>(
            '/auth/refresh',
            undefined,
            {
                skipTokenRefresh: true,
            },
        );
        return data;
    },

    csrf: async () => {
        const { data } = await csrfClient.get<string>('/auth/csrf');
        return data;
    },
};
