import axios from 'axios';
import { API } from 'features/api';
import { refreshToken, TokenType } from 'features/auth';
import qs from 'qs';

let tokenType: TokenType | undefined;
let accessToken: string | undefined;

const createDefaultClient = (baseURL?: string) =>
    axios.create({
        baseURL,
        paramsSerializer: {
            serialize: (params) =>
                qs.stringify(params, {
                    arrayFormat: 'comma',
                }),
        },
        // TODO transformRequest
        // TODO transformResponse
        withCredentials: true,
    });

export const rootClient = createDefaultClient(API.ROOT);
export const securityClient = createDefaultClient(API.SECURITY);
export const chatsClient = createDefaultClient(API.CHATS);

export const setUpTokenType = (type?: TokenType) => {
    tokenType = type;
};

export const setUpAccessToken = (token?: string) => {
    accessToken = token;
};

const buildAuthorizationToken = () => {
    if (tokenType && accessToken) {
        return `${tokenType} ${accessToken}`;
    }
    if (accessToken) {
        return accessToken;
    }
    return undefined;
};

const setupAuthorizationInterceptor = (client: typeof rootClient) => {
    client.interceptors.request.use((config) => {
        // eslint-disable-next-line no-param-reassign
        const token = buildAuthorizationToken();
        if (token) {
            // eslint-disable-next-line no-param-reassign
            config.headers.Authorization = token;
        }
        return config;
    });
};

const setupRefreshInterceptor = (client: typeof rootClient) => {
    client.interceptors.response.use(
        (response) => response,
        async (error) => {
            if (!axios.isAxiosError(error)) {
                return Promise.reject(error);
            }

            const { config } = error;
            if (!config) {
                return Promise.reject(error);
            }
            if (config.isTokenRefresh) {
                return Promise.reject(error);
            }

            const code = error.response?.data?.code;
            if (code !== 'SEC-AUTH-002') {
                return Promise.reject(error);
            }

            config.isTokenRefresh = true;
            try {
                await refreshToken();
                return client(config);
            } catch {
                return Promise.reject(error);
            }
        },
    );
};

setupAuthorizationInterceptor(rootClient);
setupAuthorizationInterceptor(securityClient);
setupAuthorizationInterceptor(chatsClient);

setupRefreshInterceptor(rootClient);
setupRefreshInterceptor(securityClient);
setupRefreshInterceptor(chatsClient);
