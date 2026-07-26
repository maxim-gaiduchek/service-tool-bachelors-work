import {
    EllipsisOutlined,
    LogoutOutlined,
    SettingOutlined,
    UserOutlined,
    UserSwitchOutlined,
} from '@ant-design/icons';
import { useQueryClient } from '@tanstack/react-query';
import { Card, Dropdown, type MenuProps, Tooltip } from 'antd';
import { PATHS } from 'app/router/paths';
import { useAuthentication, useUser } from 'features/auth';
import {
    buildUserName,
    Role,
    rolesComparator,
    UserAvatar,
    useUserUpdateCurrentRoleMutation,
    WORKER_ROLES,
} from 'features/domain/user';
import { useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';

import { LinkIcon, TextWithIcon } from 'components/text';

export const MainLayoutSiderUserProfileCard = () => {
    const { user, isLoading: isUserLoading } = useUser();

    const { logout } = useAuthentication();
    const userRoleChangeMutation = useUserUpdateCurrentRoleMutation();

    const queryClient = useQueryClient();

    const { t } = useTranslation();
    const { lang } = useLanguageConfig();
    const ns = 'mainLayout.navigationSider.userProfileCard';

    if (!user) {
        return null;
    }

    const onLogoutClick = async () => {
        await logout();
    };

    const onUserRoleChange = async (role: Role) => {
        await userRoleChangeMutation
            .mutateAsync({ userId: user.id, role })
            .then(() => queryClient.clear());
    };

    const userRolesExcludeCurrent = user.roles
        .filter((role) => role !== user.currentRole)
        .sort(rolesComparator);

    const userCardMenuActions: MenuProps['items'] = [
        ...((userRolesExcludeCurrent?.length ?? 0) > 0
            ? [
                  {
                      key: '0',
                      icon: <UserSwitchOutlined />,
                      label: t(`${ns}.actions.changeRole`),
                      children: userRolesExcludeCurrent?.map((role, index) => ({
                          key: `0-${index}`,
                          label: (
                              <TextWithIcon icon={<UserOutlined />}>
                                  {t(`role.${role}`)}
                              </TextWithIcon>
                          ),
                          onClick: () => onUserRoleChange(role),
                      })),
                  },
              ]
            : []),
        {
            key: '1',
            icon: <LogoutOutlined />,
            label: t(`${ns}.actions.logout`),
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
            <EllipsisOutlined />
        </Dropdown>,
    ];

    let userLinkTo;

    if (WORKER_ROLES.includes(user.currentRole)) {
        userLinkTo = PATHS.SERVICE.WORKERS.DETAIL(user.id);
    } else if (user.currentRole === 'ROLE_SERVICE_COORDINATOR') {
        userLinkTo = PATHS.COMPANIES.CONTACT_PEOPLE.DETAIL(user.id);
    } else {
        userLinkTo = PATHS.USERS.DETAIL(user.id);
    }

    return (
        <Card actions={userCardActions} loading={isUserLoading}>
            <Card.Meta
                avatar={
                    <Link to={userLinkTo}>
                        <UserAvatar avatars={user.avatars} />
                    </Link>
                }
                title={
                    <Tooltip title={t(`${ns}.tooltip`)}>
                        <Link
                            to={userLinkTo}
                            style={{
                                display: 'block',
                                width: '100%',
                                overflow: 'hidden',
                                whiteSpace: 'nowrap',
                                textOverflow: 'ellipsis',
                                color: 'inherit',
                                textDecoration: 'none',
                            }}
                        >
                            {buildUserName(user, lang, false)}
                        </Link>
                    </Tooltip>
                }
                description={
                    user?.currentRole
                        ? t(`role.${user.currentRole}`)
                        : undefined
                }
            />
        </Card>
    );
};
