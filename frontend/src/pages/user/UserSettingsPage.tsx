import React from 'react';

import { SettingOutlined, UserOutlined } from '@ant-design/icons';
import { Tabs, TabsProps } from 'antd';
import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams, useSearchParams } from 'react-router-dom';

import { DocumentTitle } from 'components/meta';
import { PageHeader } from 'components/text';

import { AppSettingsPanel } from 'features/app';
import { useUser } from 'features/auth';
import { useLanguageConfig } from 'features/lang';

import { buildUserName, buildUserProfilePath } from 'features/domain/user';

import { ProfileSettingsContainer } from './containers';

type SettingsTab = 'profile' | 'app';

const SETTINGS_TABS: SettingsTab[] = ['profile', 'app'];

export const UserSettingsPage: React.FC = () => {
    const params = useParams<{ userId: string }>();
    const userId = Number(params.userId);
    const { user } = useUser();
    const [searchParams, setSearchParams] = useSearchParams();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation('settings', { keyPrefix: 'page' });

    const tabParam = searchParams.get('tab') as SettingsTab | null;
    const activeTab =
        tabParam && SETTINGS_TABS.includes(tabParam) ? tabParam : 'profile';

    const onTabChange = (tab: string) => {
        setSearchParams(
            (prev) => {
                const next = new URLSearchParams(prev);
                next.set('tab', tab);
                return next;
            },
            { replace: true },
        );
    };

    if (!user) {
        return null;
    }
    if (userId !== user.id) {
        return <Navigate to={PATHS.USERS.SETTINGS(user.id)} replace />;
    }

    const items: TabsProps['items'] = [
        {
            key: 'profile',
            icon: <UserOutlined />,
            label: t('tabs.profile'),
            children: <ProfileSettingsContainer user={user} />,
        },
        {
            key: 'app',
            icon: <SettingOutlined />,
            label: t('tabs.app'),
            children: <AppSettingsPanel />,
        },
    ];

    return (
        <>
            <DocumentTitle
                path={[t(`tabs.${activeTab}`), buildUserName(user, lang)]}
            />
            <PageHeader
                title={t('title')}
                path
                extraPath={[
                    {
                        path: buildUserName(user, lang),
                        linkTo: buildUserProfilePath(user.id, [
                            user.currentRole,
                        ]),
                    },
                    {
                        path: 'settings',
                        translationPath: 'pagePath.users.settings.title',
                    },
                ]}
            />
            <Tabs items={items} activeKey={activeTab} onChange={onTabChange} />
        </>
    );
};
