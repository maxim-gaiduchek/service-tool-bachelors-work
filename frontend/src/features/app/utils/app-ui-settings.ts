import { theme, type ThemeConfig } from 'antd';

import {
    APP_SCALES,
    APP_THEME_MODES,
    AppScale,
    AppTheme,
    AppUiSettings,
    DEFAULT_APP_UI_SETTINGS,
    LS_THEME,
    LS_UI_SETTINGS,
} from 'features/app';

const FONT_SIZES: Record<AppScale, number> = {
    small: 12,
    middle: 14,
    large: 16,
};

const pick = <T>(value: unknown, allowed: T[], fallback: T): T =>
    allowed.includes(value as T) ? (value as T) : fallback;

export const readAppUiSettings = (): AppUiSettings => {
    try {
        const stored = JSON.parse(
            localStorage.getItem(LS_UI_SETTINGS) ?? '{}',
        ) as Partial<Record<keyof AppUiSettings, unknown>>;
        const legacyTheme =
            localStorage.getItem(LS_THEME) === 'dark' ? 'dark' : undefined;
        return {
            theme: pick(
                stored.theme ?? legacyTheme,
                APP_THEME_MODES,
                DEFAULT_APP_UI_SETTINGS.theme,
            ),
            scale: pick(
                stored.scale,
                APP_SCALES,
                DEFAULT_APP_UI_SETTINGS.scale,
            ),
            motion:
                typeof stored.motion === 'boolean'
                    ? stored.motion
                    : DEFAULT_APP_UI_SETTINGS.motion,
        };
    } catch {
        return DEFAULT_APP_UI_SETTINGS;
    }
};

export const storeAppUiSettings = (settings: AppUiSettings) => {
    try {
        localStorage.setItem(LS_UI_SETTINGS, JSON.stringify(settings));
        localStorage.removeItem(LS_THEME);
    } catch {
        // storage is unavailable: settings live until a reload
    }
};

export const buildThemeConfig = (
    settings: AppUiSettings,
    appTheme: AppTheme,
): ThemeConfig => ({
    algorithm:
        appTheme === 'dark' ? theme.darkAlgorithm : theme.defaultAlgorithm,
    token: {
        fontSize: FONT_SIZES[settings.scale],
        motion: settings.motion,
    },
});

const DARK_SCHEME_QUERY = '(prefers-color-scheme: dark)';

export const subscribeSystemTheme = (onChange: () => void) => {
    const media = window.matchMedia(DARK_SCHEME_QUERY);
    media.addEventListener('change', onChange);
    return () => media.removeEventListener('change', onChange);
};

export const getSystemTheme = (): AppTheme =>
    window.matchMedia(DARK_SCHEME_QUERY).matches ? 'dark' : 'light';
