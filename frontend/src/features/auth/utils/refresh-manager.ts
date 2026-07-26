let refreshPromise: Promise<void> | null = null;
let refreshFunc: (() => Promise<void>) | null = null;

export const setRefreshFunction = (refresh: () => Promise<void>) => {
    refreshFunc = refresh;
};

export const refreshToken = async () => {
    if (!refreshFunc) {
        throw new Error('Refresh function is not initialized');
    }
    if (refreshPromise) {
        return refreshPromise;
    }
    refreshPromise = refreshFunc().finally(() => {
        refreshPromise = null;
    });
    return refreshPromise;
};
