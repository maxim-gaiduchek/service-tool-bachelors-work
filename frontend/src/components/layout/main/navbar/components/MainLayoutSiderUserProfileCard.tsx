import {
    EllipsisOutlined,
    LoadingOutlined,
    LogoutOutlined,
    SettingOutlined,
    UserSwitchOutlined,
} from '@ant-design/icons';
import { useQueryClient } from '@tanstack/react-query';
import { Card, Dropdown, type MenuProps, Tooltip } from 'antd';
import { getRoleDependentQueryKeys } from 'app/queries';
import { PATHS } from 'app/router/paths';
import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';

import { LinkIcon } from 'components/text';

import { invalidateQueryKeys } from 'features/api';
import { useAuthentication, useUser } from 'features/auth';
import { ignoreRequestError } from 'features/errors';
import { useLanguageConfig } from 'features/lang';

import {
    buildUserName,
    buildUserProfilePath,
    Role,
    RoleBadge,
    rolesComparator,
    UserAvatar,
    useUserUpdateCurrentRoleMutation,
} from 'features/domain/user';

import styles from './MainLayoutSiderUserProfileCard.module.scss';

export const MainLayoutSiderUserProfileCard = () => {
    const { user } = useUser();

    const { logout } = useAuthentication();
    const userRoleChangeMutation = useUserUpdateCurrentRoleMutation();

    const queryClient = useQueryClient();

    const { t } = useTranslation('layout', {
        keyPrefix: 'mainLayout.navigationSider.userProfileCard',
    });
    const { lang } = useLanguageConfig();

    if (!user) {
        return null;
    }

    const onLogoutClick = async () => {
        await logout();
    };

    const onUserRoleChange = (role: Role) =>
        userRoleChangeMutation
            .mutateAsync({ userId: user.id, role })
            .then(() =>
                invalidateQueryKeys(queryClient, getRoleDependentQueryKeys()),
            )
            .catch(ignoreRequestError);

    const isRoleChanging = userRoleChangeMutation.isPending;

    const userRolesExcludeCurrent = user.roles
        .filter((role) => role !== user.currentRole)
        .sort(rolesComparator);

    const userCardMenuActions: MenuProps['items'] = [
        ...((userRolesExcludeCurrent?.length ?? 0) > 0
            ? [
                  {
                      key: '0',
                      icon: <UserSwitchOutlined />,
                      label: t('actions.changeRole'),
                      disabled: isRoleChanging,
                      children: userRolesExcludeCurrent?.map((role, index) => ({
                          key: `0-${index}`,
                          label: <RoleBadge role={role} />,
                          onClick: () => onUserRoleChange(role),
                      })),
                  },
              ]
            : []),
        {
            key: '1',
            icon: <LogoutOutlined />,
            label: t('actions.logout'),
            onClick: onLogoutClick,
        },
    ];

    const userCardActions = [
        <LinkIcon
            to={PATHS.USERS.SETTINGS(user.id)}
            icon={<SettingOutlined />}
            key="settings"
        />,
        <Dropdown
            key="more"
            menu={{ items: userCardMenuActions }}
            trigger={['click']}
        >
            {isRoleChanging ? <LoadingOutlined /> : <EllipsisOutlined />}
        </Dropdown>,
    ];

    const userLinkTo = buildUserProfilePath(user.id, [user.currentRole]);

    return (
        <Card actions={userCardActions}>
            <Card.Meta
                avatar={
                    <Link to={userLinkTo}>
                        <UserAvatar avatars={user.avatars} />
                    </Link>
                }
                title={
                    <Tooltip title={t('tooltip')}>
                        <Link to={userLinkTo} className={styles.userName}>
                            {buildUserName(user, lang, false)}
                        </Link>
                    </Tooltip>
                }
                description={
                    user.currentRole && <RoleBadge role={user.currentRole} />
                }
            />
        </Card>
    );
};
