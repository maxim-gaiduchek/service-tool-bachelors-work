export type TokenStatus = 'valid' | 'refreshing' | 'invalid';

let tokenStatus: TokenStatus = 'invalid';
let refreshPromise: Promise<void> | null = null;
let refreshFunc: (() => Promise<void>) | null = null;

export const getTokenStatus = () => tokenStatus;

export const setTokenStatus = (status: TokenStatus) => {
    tokenStatus = status;
};

export const setRefreshFunction = (refresh: () => Promise<void>) => {
    refreshFunc = refresh;
};

export const refreshToken = async () => {
    if (refreshPromise) {
        return refreshPromise;
    }
    if (!refreshFunc) {
        throw new Error('Refresh function is not initialized');
    }

    tokenStatus = 'refreshing';

    refreshPromise = refreshFunc()
        .then(() => {
            tokenStatus = 'valid';
        })
        .catch((error) => {
            tokenStatus = 'invalid';
            throw error;
        })
        .finally(() => {
            refreshPromise = null;
        });
    return refreshPromise;
};
