import React, { useState } from 'react';

import { SettingOutlined } from '@ant-design/icons';
import { Button, Divider, Popover } from 'antd';
import { PATHS } from 'app/router/paths';
import { useTranslation } from 'react-i18next';
import { Link, useLocation } from 'react-router-dom';

import { ThemeModeSegmented } from 'features/app';
import { useUser } from 'features/auth';
import { LanguageSelector } from 'features/lang';

import styles from './MainLayoutHeaderSettings.module.scss';

interface MainLayoutHeaderSettingsProps {
    className?: string;
}

export const MainLayoutHeaderSettings: React.FC<
    MainLayoutHeaderSettingsProps
> = ({ className }) => {
    const { user } = useUser();
    const { pathname } = useLocation();
    const [open, setOpen] = useState(false);

    const { t } = useTranslation('settings');

    const settingsPath = user && PATHS.USERS.SETTINGS(user.id);

    const content = (
        <div className={styles.content}>
            <div className={styles.section}>
                <span className={styles.label}>{t('app.theme.label')}</span>
                <ThemeModeSegmented block vertical />
            </div>
            <div className={styles.section}>
                <span className={styles.label}>{t('app.language.label')}</span>
                <LanguageSelector />
            </div>
            {settingsPath && (
                <>
                    <Divider className={styles.divider} />
                    <Link
                        to={`${settingsPath}?tab=app`}
                        replace={pathname === settingsPath}
                        className={styles.link}
                        onClick={() => setOpen(false)}
                    >
                        <SettingOutlined />
                        {t('page.siteSettingsLink')}
                    </Link>
                </>
            )}
        </div>
    );

    return (
        <Popover
            trigger="click"
            placement="bottomRight"
            open={open}
            onOpenChange={setOpen}
            content={content}
        >
            <Button
                icon={<SettingOutlined />}
                aria-label={t('page.title')}
                className={className}
            />
        </Popover>
    );
};
