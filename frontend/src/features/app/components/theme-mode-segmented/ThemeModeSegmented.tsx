import React from 'react';

import { DesktopOutlined, MoonOutlined, SunOutlined } from '@ant-design/icons';
import { Segmented, SegmentedProps } from 'antd';
import { useTranslation } from 'react-i18next';

import { useAppConfig } from 'features/app/providers';
import { APP_THEME_MODES, AppThemeMode } from 'features/app/types';

const THEME_MODE_ICONS: Record<AppThemeMode, React.ReactNode> = {
    system: <DesktopOutlined />,
    light: <SunOutlined />,
    dark: <MoonOutlined />,
};

type ThemeModeSegmentedProps = Omit<
    SegmentedProps<AppThemeMode>,
    'value' | 'options' | 'onChange' | 'ref'
>;

export const ThemeModeSegmented: React.FC<ThemeModeSegmentedProps> = (
    props,
) => {
    const { uiSettings, updateUiSettings } = useAppConfig();
    const { t } = useTranslation('settings', {
        keyPrefix: 'app.theme.options',
    });

    return (
        <Segmented<AppThemeMode>
            {...props}
            value={uiSettings.theme}
            options={APP_THEME_MODES.map((mode) => ({
                value: mode,
                icon: THEME_MODE_ICONS[mode],
                label: t(mode),
            }))}
            onChange={(theme) => updateUiSettings({ theme })}
        />
    );
};
