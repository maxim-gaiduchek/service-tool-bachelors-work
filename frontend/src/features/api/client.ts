import axios from 'axios';
import qs from 'qs';

import { API } from 'features/api';
import {
    getTokenStatus,
    initializeCsrfToken,
    refreshToken,
    TokenType,
} from 'features/auth';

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
        withCredentials: true,
        withXSRFToken: true,
        xsrfCookieName: 'XSRF-TOKEN',
        xsrfHeaderName: 'X-XSRF-TOKEN',
        // TODO transformRequest
        // TODO transformResponse
    });

type DefaultClient = ReturnType<typeof createDefaultClient>;

export const rootClient = createDefaultClient(API.ROOT);
export const securityClient = createDefaultClient(API.SECURITY);
export const chatsClient = createDefaultClient(API.CHATS);
export const csrfClient = axios.create({
    baseURL: API.SECURITY,
    withCredentials: true,
});

export const setUpTokenType = (type: TokenType | undefined) => {
    tokenType = type;
};

export const setUpAccessToken = (token: string | undefined) => {
    accessToken = token;
};

export const getAccessToken = () => accessToken;

const buildAuthorizationToken = () => {
    if (tokenType && accessToken) {
        return `${tokenType} ${accessToken}`;
    }
    if (accessToken) {
        return accessToken;
    }
    return undefined;
};

const setupAuthorizationInterceptor = (client: DefaultClient) => {
    client.interceptors.request.use((config) => {
        const token = buildAuthorizationToken();
        if (token) {
            // eslint-disable-next-line no-param-reassign
            config.headers.Authorization = token;
        }
        return config;
    });
};

const setupRefreshInterceptor = (client: DefaultClient) => {
    client.interceptors.response.use(
        (response) => response,
        async (error) => {
            if (!axios.isAxiosError(error)) {
                return Promise.reject(error);
            }

            const { config } = error;
            if (!config || config.skipTokenRefresh || config.tokenRefreshed) {
                return Promise.reject(error);
            }

            const code = error.response?.data?.code;
            if (code !== 'SEC-AUTH-002') {
                return Promise.reject(error);
            }

            if (getTokenStatus() === 'invalid') {
                return Promise.reject(error);
            }

            try {
                await refreshToken();
            } catch {
                return Promise.reject(error);
            }
            return client({ ...config, tokenRefreshed: true });
        },
    );
};

const setupCsrfInterceptor = (client: DefaultClient) => {
    if (import.meta.env.DEV) {
        return;
    }
    client.interceptors.request.use(async (config) => {
        const method = config.method?.toUpperCase();
        if (method && !['GET', 'HEAD', 'OPTIONS', 'TRACE'].includes(method)) {
            await initializeCsrfToken();
        }
        return config;
    });
    client.interceptors.response.use(
        (response) => response,
        async (error) => {
            if (!axios.isAxiosError(error)) {
                return Promise.reject(error);
            }
            const { config } = error;
            const code = error.response?.data?.code;
            if (!config || config.csrfRetried || code !== 'SEC-AUTH-007') {
                return Promise.reject(error);
            }
            try {
                await initializeCsrfToken({ force: true });
            } catch {
                return Promise.reject(error);
            }
            return client({ ...config, csrfRetried: true });
        },
    );
};

setupAuthorizationInterceptor(rootClient);
setupAuthorizationInterceptor(securityClient);
setupAuthorizationInterceptor(chatsClient);

setupRefreshInterceptor(rootClient);
setupRefreshInterceptor(securityClient);
setupRefreshInterceptor(chatsClient);

setupCsrfInterceptor(rootClient);
setupCsrfInterceptor(securityClient);
setupCsrfInterceptor(chatsClient);
