import React, { PropsWithChildren, useEffect, useMemo } from 'react';

import {
    NavigationType,
    useLocation,
    useNavigate,
    useNavigationType,
} from 'react-router-dom';

import { createContext } from 'utils/create-context';

const SS_HISTORY_KEYS = 'app_history_keys';
const INITIAL_LOCATION_KEY = 'default';

interface NavigationHistoryValue {
    canGoBack: boolean;
    canGoForward: boolean;
    goBack: () => void;
    goForward: () => void;
}

const [useNavigationHistory, NavigationHistoryContextProvider] =
    createContext<NavigationHistoryValue>({
        contextDebugName: 'useNavigationHistory',
    });

const getHistoryIndex = (): number => {
    const idx = (window.history.state as { idx?: unknown } | null)?.idx;
    return typeof idx === 'number' ? idx : 0;
};

const readStoredKeys = (): string[] => {
    try {
        const keys: unknown = JSON.parse(
            sessionStorage.getItem(SS_HISTORY_KEYS) ?? '[]',
        );
        return Array.isArray(keys) ? keys.map(String) : [];
    } catch {
        return [];
    }
};

const storeKeys = (keys: string[]) => {
    try {
        sessionStorage.setItem(SS_HISTORY_KEYS, JSON.stringify(keys));
    } catch {
        // without storage the forward state is kept only until a reload
    }
};

const buildHistoryKeys = (
    keys: string[],
    index: number,
    key: string,
    navigationType: NavigationType,
): string[] => {
    const keepForward =
        navigationType === NavigationType.Replace ||
        (navigationType === NavigationType.Pop && key !== INITIAL_LOCATION_KEY);
    const result = keepForward ? [...keys] : keys.slice(0, index + 1);
    result[index] = key;
    return result;
};

export const NavigationHistoryProvider: React.FC<PropsWithChildren> = ({
    children,
}) => {
    const location = useLocation();
    const navigationType = useNavigationType();
    const navigate = useNavigate();

    const index = getHistoryIndex();

    const keys = useMemo(
        () =>
            buildHistoryKeys(
                readStoredKeys(),
                index,
                location.key,
                navigationType,
            ),
        [index, location.key, navigationType],
    );

    useEffect(() => {
        storeKeys(keys);
    }, [keys]);

    const value = useMemo<NavigationHistoryValue>(
        () => ({
            canGoBack: index > 0,
            canGoForward: index < keys.length - 1,
            goBack: () => navigate(-1),
            goForward: () => navigate(1),
        }),
        [index, keys.length, navigate],
    );

    return (
        <NavigationHistoryContextProvider value={value}>
            {children}
        </NavigationHistoryContextProvider>
    );
};

export { useNavigationHistory };
