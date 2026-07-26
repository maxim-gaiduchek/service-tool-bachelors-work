import React, {Dispatch, type PropsWithChildren, SetStateAction, useEffect, useMemo, useState,} from 'react';

import {ConfigProvider, theme, type ThemeConfig} from 'antd';
import {AppTheme, LS_THEME} from 'features/app';
import {antdLocaleMap, useLanguageConfig} from 'features/lang';

import {createContext} from 'utils/create-context';

interface AppConfigValue {
    themeConfig: ThemeConfig;
    setThemeConfig: Dispatch<SetStateAction<ThemeConfig>>;
    appTheme: AppTheme;
    setAppTheme: Dispatch<SetStateAction<AppTheme>>;
}

const [useAppConfig, AppConfigProvider] = createContext<AppConfigValue>({
    contextDebugName: 'useAppConfig',
});

export const AntDesignProvider: React.FC<PropsWithChildren> = ({
    children,
}) => {
    const { lang } = useLanguageConfig();

    const [appTheme, setAppTheme] = useState<AppTheme>(
        (localStorage.getItem(LS_THEME) as AppTheme | undefined) ?? 'light',
    );

    const [themeConfig, setThemeConfig] = useState<ThemeConfig>({
        algorithm:
            appTheme === 'light' ? theme.defaultAlgorithm : theme.darkAlgorithm,
    });

    const appConfig = useMemo<AppConfigValue>(
        () => ({
            themeConfig,
            setThemeConfig,
            appTheme,
            setAppTheme,
        }),
        [appTheme, themeConfig],
    );

    useEffect(() => {
        setThemeConfig((prevState) => ({
            ...prevState,
            algorithm:
                appTheme === 'light'
                    ? theme.defaultAlgorithm
                    : theme.darkAlgorithm,
        }));
        localStorage.setItem(LS_THEME, appTheme);
    }, [appTheme]);

    return (
        <AppConfigProvider value={appConfig}>
            <ConfigProvider
                theme={appConfig.themeConfig}
                componentSize="middle"
                locale={antdLocaleMap[lang]}
            >
                {children}
            </ConfigProvider>
        </AppConfigProvider>
    );
};

export { useAppConfig };
