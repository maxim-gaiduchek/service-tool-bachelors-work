import { useMemo } from 'react';

import {
    ContactsOutlined,
    EnvironmentOutlined,
    FileTextOutlined,
    GlobalOutlined,
    HomeOutlined,
    MessageOutlined,
    SettingOutlined,
    TeamOutlined,
    ToolOutlined,
    TruckOutlined,
} from '@ant-design/icons';
import { Menu } from 'antd';
import { ItemType, MenuItemType, SubMenuType } from 'antd/es/menu/interface';
import { PATHS } from 'app/router/paths';
import { useTranslation } from 'react-i18next';
import { Link, useLocation } from 'react-router-dom';

import { useUser } from 'features/auth';

import { UnreadMessagesCountBadge } from 'features/domain/chat';
import { OpenServiceRequestsCountBadge } from 'features/domain/service-request';
import { Role } from 'features/domain/user';

import styles from './MainLayoutNavbarMenu.module.scss';

type NavigationMenuItem = MenuItemType & {
    allowedRoles?: Role[];
    pathPrefix: string;
};

type NavigationSubMenuItem = SubMenuType & {
    allowedRoles?: Role[];
    children: NavigationMenuItem[];
};

export const MainLayoutNavbarMenu = () => {
    const { user } = useUser();
    const currentRole = user?.currentRole;

    const location = useLocation();

    const { t } = useTranslation('layout', {
        keyPrefix: 'mainLayout.navigationSider',
    });

    const allNavbarMenuItems: NavigationSubMenuItem[] = [
        {
            key: 'communications',
            label: t('communications.title'),
            icon: <TeamOutlined />,
            children: [
                {
                    key: 'communications-chats',
                    pathPrefix: PATHS.COMMUNICATIONS.CHATS.ROOT,
                    label: t('communications.chats'),
                    icon: <MessageOutlined />,
                    extra: <UnreadMessagesCountBadge />,
                },
            ],
        },
        {
            key: 'service',
            label: t('service.title'),
            icon: <ToolOutlined />,
            children: [
                {
                    key: 'service-requests',
                    pathPrefix: PATHS.SERVICE.REQUESTS.ROOT,
                    label: t('service.requests'),
                    icon: <FileTextOutlined />,
                    extra: <OpenServiceRequestsCountBadge />,
                },
                {
                    key: 'service-workers',
                    pathPrefix: PATHS.SERVICE.WORKERS.ROOT,
                    label: t('service.workers'),
                    icon: <TeamOutlined />,
                    allowedRoles: ['ROLE_ADMIN', 'ROLE_SERVICE_MANAGER'],
                },
            ],
        },
        {
            key: 'trucks',
            label: t('trucks.title'),
            icon: <TruckOutlined />,
            children: [
                {
                    key: 'trucks-root',
                    pathPrefix: PATHS.TRUCKS.ROOT,
                    label: t('trucks.trucks'),
                    icon: <TruckOutlined />,
                },
                {
                    key: 'trucks-attachments-root',
                    pathPrefix: PATHS.TRUCKS.ATTACHMENTS.ROOT,
                    label: t('trucks.attachments'),
                    icon: <ToolOutlined />,
                },
            ],
        },
        {
            key: 'companies',
            label: t('companies.title'),
            icon: <TeamOutlined />,
            children: [
                {
                    key: 'companies-root',
                    pathPrefix: PATHS.COMPANIES.ROOT,
                    allowedRoles: [
                        'ROLE_ADMIN',
                        'ROLE_SERVICE_COORDINATOR',
                        'ROLE_SERVICE_MANAGER',
                    ],
                    label: t('companies.companies'),
                    icon: <HomeOutlined />,
                },
                {
                    key: 'companies-contact-people',
                    pathPrefix: PATHS.COMPANIES.CONTACT_PEOPLE.ROOT,
                    allowedRoles: [
                        'ROLE_ADMIN',
                        'ROLE_SERVICE_COORDINATOR',
                        'ROLE_SERVICE_MANAGER',
                    ],
                    label: t('companies.contacts'),
                    icon: <ContactsOutlined />,
                },
                {
                    key: 'companies-contracts',
                    pathPrefix: PATHS.COMPANIES.CONTRACTS.ROOT,
                    label: t('companies.contracts'),
                    icon: <FileTextOutlined />,
                },
            ],
        },
        {
            key: 'regions',
            label: t('regions.title'),
            icon: <GlobalOutlined />,
            allowedRoles: [
                'ROLE_ADMIN',
                'ROLE_SERVICE_MANAGER',
                'ROLE_SERVICE_COORDINATOR',
            ],
            children: [
                {
                    key: 'regions-root',
                    pathPrefix: PATHS.REGIONS.ROOT,
                    label: t('regions.regions'),
                    icon: <GlobalOutlined />,
                },
                {
                    key: 'regions-locations',
                    pathPrefix: PATHS.LOCATIONS.ROOT,
                    label: t('regions.locations'),
                    icon: <EnvironmentOutlined />,
                },
            ],
        },
        {
            key: 'settings',
            label: t('settings.title'),
            icon: <SettingOutlined />,
            allowedRoles: ['ROLE_ADMIN'],
            children: [
                {
                    key: 'settings-trucks',
                    pathPrefix: PATHS.SETTINGS.UNITS,
                    label: t('settings.trucks'),
                    icon: <TruckOutlined />,
                },
                {
                    key: 'settings-requests',
                    pathPrefix: PATHS.SETTINGS.REQUESTS,
                    label: t('settings.requests'),
                    icon: <FileTextOutlined />,
                },
            ],
        },
    ];
    const siderMenuItems: NavigationSubMenuItem[] = allNavbarMenuItems
        .filter(
            (item) =>
                !item.allowedRoles ||
                (currentRole && item.allowedRoles.includes(currentRole)),
        )
        .map((item) => ({
            ...item,
            children: item.children?.filter(
                (child: NavigationMenuItem) =>
                    !child.allowedRoles ||
                    (currentRole && child.allowedRoles.includes(currentRole)),
            ),
        }));

    const defaultOpenKeys = siderMenuItems.map((item) => item.key);

    const selectedKeys = useMemo(() => {
        const path = location.pathname;
        const selectedKeysCandidates = siderMenuItems
            .flatMap((item) => item.children)
            .filter((subitem) => path.startsWith(subitem.pathPrefix))
            .map((subitem) => subitem.key as string);
        const selectedKey = selectedKeysCandidates.at(-1);
        return selectedKey ? [selectedKey] : undefined;
    }, [location.pathname, siderMenuItems]);

    const toMenuItem = ({
        key,
        icon,
        extra,
        label,
        pathPrefix,
    }: NavigationMenuItem): ItemType => ({
        key,
        icon,
        extra,
        label: (
            <Link to={pathPrefix} replace={location.pathname === pathPrefix}>
                {label}
            </Link>
        ),
    });

    const menuItems: ItemType[] = siderMenuItems.map(
        ({ key, icon, label, children }) => ({
            key,
            icon,
            label,
            children: children.map(toMenuItem),
        }),
    );

    return (
        <Menu
            mode="inline"
            inlineCollapsed={false}
            items={menuItems}
            defaultOpenKeys={defaultOpenKeys}
            selectedKeys={selectedKeys}
            className={styles.menu}
        />
    );
};
