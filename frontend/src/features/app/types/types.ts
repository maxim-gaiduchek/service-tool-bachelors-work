export const LS_THEME = 'app_theme';
export const LS_UI_SETTINGS = 'app_ui_settings';

export type AppTheme = 'light' | 'dark';

export type AppThemeMode = 'system' | AppTheme;

export const APP_THEME_MODES: AppThemeMode[] = ['system', 'light', 'dark'];

export type AppScale = 'small' | 'middle' | 'large';

export const APP_SCALES: AppScale[] = ['small', 'middle', 'large'];

export interface AppUiSettings {
    theme: AppThemeMode;
    scale: AppScale;
    motion: boolean;
}

export const DEFAULT_APP_UI_SETTINGS: AppUiSettings = {
    theme: 'system',
    scale: 'middle',
    motion: true,
};
