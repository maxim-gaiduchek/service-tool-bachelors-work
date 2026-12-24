import React, {
    type PropsWithChildren,
    useCallback,
    useEffect,
    useMemo,
    useState,
    useSyncExternalStore,
} from 'react';

import { ConfigProvider } from 'antd';

import { createContext } from 'utils/create-context';

import {
    AppTheme,
    AppUiSettings,
    DEFAULT_APP_UI_SETTINGS,
} from 'features/app/types';
import {
    buildThemeConfig,
    getSystemTheme,
    readAppUiSettings,
    storeAppUiSettings,
    subscribeSystemTheme,
} from 'features/app/utils';
import { antdLocaleMap, useLanguageConfig } from 'features/lang';

interface AppConfigValue {
    uiSettings: AppUiSettings;
    updateUiSettings: (settings: Partial<AppUiSettings>) => void;
    resetUiSettings: () => void;
    appTheme: AppTheme;
}

const [useAppConfig, AppConfigProvider] = createContext<AppConfigValue>({
    contextDebugName: 'useAppConfig',
});

export const AntDesignProvider: React.FC<PropsWithChildren> = ({
    children,
}) => {
    const { lang } = useLanguageConfig();

    const [uiSettings, setUiSettings] =
        useState<AppUiSettings>(readAppUiSettings);

    const updateUiSettings = useCallback(
        (settings: Partial<AppUiSettings>) =>
            setUiSettings((prev) => ({ ...prev, ...settings })),
        [],
    );

    const resetUiSettings = useCallback(
        () => setUiSettings(DEFAULT_APP_UI_SETTINGS),
        [],
    );

    useEffect(() => {
        storeAppUiSettings(uiSettings);
    }, [uiSettings]);

    const systemTheme = useSyncExternalStore(
        subscribeSystemTheme,
        getSystemTheme,
    );
    const appTheme: AppTheme =
        uiSettings.theme === 'system' ? systemTheme : uiSettings.theme;

    const themeConfig = useMemo(
        () => buildThemeConfig(uiSettings, appTheme),
        [appTheme, uiSettings],
    );

    const appConfig = useMemo<AppConfigValue>(
        () => ({
            uiSettings,
            updateUiSettings,
            resetUiSettings,
            appTheme,
        }),
        [appTheme, resetUiSettings, uiSettings, updateUiSettings],
    );

    return (
        <AppConfigProvider value={appConfig}>
            <ConfigProvider
                theme={themeConfig}
                componentSize={uiSettings.scale}
                locale={antdLocaleMap[lang]}
            >
                {children}
            </ConfigProvider>
        </AppConfigProvider>
    );
};

export { useAppConfig };
