import { securityClient } from 'features/api';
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
        const { data } =
            await securityClient.get<JwtTokensDto>('/auth/refresh');

        return data;
    },
};
