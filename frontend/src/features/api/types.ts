import 'axios';

declare module 'axios' {
    interface AxiosRequestConfig {
        isTokenRefresh?: boolean;
    }
}
