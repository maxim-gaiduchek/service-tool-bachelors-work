import React from 'react';

import { ReloadOutlined } from '@ant-design/icons';
import { Button, Form, Segmented, Switch } from 'antd';
import { useTranslation } from 'react-i18next';

import { useScreenBreakpoints } from 'components/layout';

import { APP_SCALES, ThemeModeSegmented, useAppConfig } from 'features/app';
import { LanguageSelector } from 'features/lang';

import styles from './AppSettingsPanel.module.scss';

export const AppSettingsPanel: React.FC = () => {
    const { uiSettings, updateUiSettings, resetUiSettings } = useAppConfig();
    const { t } = useTranslation('settings', { keyPrefix: 'app' });
    const { isPhone } = useScreenBreakpoints();

    const segmentedOptions = <T extends string>(field: string, values: T[]) =>
        values.map((value) => ({
            value,
            label: t(`${field}.options.${value as string}`),
        }));

    return (
        <Form layout="vertical" className={styles.panel}>
            <Form.Item label={t('theme.label')} extra={t('theme.description')}>
                <ThemeModeSegmented block vertical={isPhone} />
            </Form.Item>
            <Form.Item
                label={t('language.label')}
                extra={t('language.description')}
            >
                <LanguageSelector />
            </Form.Item>
            <Form.Item label={t('scale.label')} extra={t('scale.description')}>
                <Segmented
                    block
                    vertical={isPhone}
                    value={uiSettings.scale}
                    options={segmentedOptions('scale', APP_SCALES)}
                    onChange={(scale) => updateUiSettings({ scale })}
                />
            </Form.Item>
            <Form.Item
                label={t('motion.label')}
                extra={t('motion.description')}
            >
                <Switch
                    checked={uiSettings.motion}
                    onChange={(motion) => updateUiSettings({ motion })}
                />
            </Form.Item>
            <div className={styles.footer}>
                <Button icon={<ReloadOutlined />} onClick={resetUiSettings}>
                    {t('reset')}
                </Button>
                <span className={styles.hint}>{t('storedLocally')}</span>
            </div>
        </Form>
    );
};
