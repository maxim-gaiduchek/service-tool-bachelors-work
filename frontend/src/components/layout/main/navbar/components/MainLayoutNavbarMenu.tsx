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
import { ItemType, SubMenuType } from 'antd/es/menu/interface';
import { PATHS } from 'app/router/paths';
import { useUser } from 'features/auth';
import { UnreadMessagesCountBadge } from 'features/domain/chat';
import { Role } from 'features/domain/user';
import { useTranslation } from 'react-i18next';
import { useLocation, useNavigate } from 'react-router-dom';

type NavigationMenuItem = ItemType & {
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

    const navigate = useNavigate();
    const location = useLocation();

    const { t } = useTranslation();
    const ns = 'mainLayout.navigationSider';

    const allNavbarMenuItems: NavigationSubMenuItem[] = [
        {
            key: 'communications',
            label: t(`${ns}.communications.title`),
            icon: <TeamOutlined />,
            children: [
                {
                    key: 'communications-chats',
                    pathPrefix: PATHS.COMMUNICATIONS.CHATS.ROOT,
                    label: t(`${ns}.communications.chats`),
                    icon: <MessageOutlined />,
                    onClick: () => navigate(PATHS.COMMUNICATIONS.CHATS.ROOT),
                    extra: (
                        <UnreadMessagesCountBadge key="mainLayoutNavbarMenuCommunicationsChats" />
                    ),
                },
            ],
        },
        {
            key: 'service',
            label: t(`${ns}.service.title`),
            icon: <ToolOutlined />,
            children: [
                {
                    key: 'service-requests',
                    pathPrefix: PATHS.SERVICE.REQUESTS.ROOT,
                    label: t(`${ns}.service.requests`),
                    icon: <FileTextOutlined />,
                    onClick: () => navigate(PATHS.SERVICE.REQUESTS.ROOT),
                },
                {
                    key: 'service-workers',
                    pathPrefix: PATHS.SERVICE.WORKERS.ROOT,
                    label: t(`${ns}.service.workers`),
                    icon: <TeamOutlined />,
                    allowedRoles: ['ROLE_ADMIN'],
                    onClick: () => navigate(PATHS.SERVICE.WORKERS.ROOT),
                },
            ],
        },
        {
            key: 'forklifts',
            label: t(`${ns}.forklifts.title`),
            icon: <TruckOutlined />,
            children: [
                {
                    key: 'forklifts-root',
                    pathPrefix: PATHS.FORKLIFTS.ROOT,
                    label: t(`${ns}.forklifts.forklifts`),
                    icon: <TruckOutlined />,
                    onClick: () => navigate(PATHS.FORKLIFTS.ROOT),
                },
                {
                    key: 'forklifts-attachments-root',
                    pathPrefix: PATHS.FORKLIFTS.ATTACHMENTS.ROOT,
                    label: t(`${ns}.forklifts.attachments`),
                    icon: <ToolOutlined />,
                    onClick: () => navigate(PATHS.FORKLIFTS.ATTACHMENTS.ROOT),
                },
            ],
        },
        {
            key: 'companies',
            label: t(`${ns}.companies.title`),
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
                    label: t(`${ns}.companies.companies`),
                    icon: <HomeOutlined />,
                    onClick: () => navigate(PATHS.COMPANIES.ROOT),
                },
                {
                    key: 'companies-contact-people',
                    pathPrefix: PATHS.COMPANIES.CONTACT_PEOPLE.ROOT,
                    allowedRoles: [
                        'ROLE_ADMIN',
                        'ROLE_SERVICE_COORDINATOR',
                        'ROLE_SERVICE_MANAGER',
                    ],
                    label: t(`${ns}.companies.contacts`),
                    icon: <ContactsOutlined />,
                    onClick: () =>
                        navigate(PATHS.COMPANIES.CONTACT_PEOPLE.ROOT),
                },
                {
                    key: 'companies-contracts',
                    pathPrefix: PATHS.COMPANIES.CONTRACTS.ROOT,
                    allowedRoles: [
                        'ROLE_ADMIN',
                        'ROLE_SERVICE_COORDINATOR',
                        'ROLE_SERVICE_MANAGER',
                    ],
                    label: t(`${ns}.companies.contracts`),
                    icon: <FileTextOutlined />,
                    onClick: () => navigate(PATHS.COMPANIES.CONTRACTS.ROOT),
                },
            ],
        },
        {
            key: 'regions',
            label: t(`${ns}.regions.title`),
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
                    label: t(`${ns}.regions.regions`),
                    icon: <GlobalOutlined />,
                    onClick: () => navigate(PATHS.REGIONS.ROOT),
                },
                {
                    key: 'regions-locations',
                    pathPrefix: PATHS.LOCATIONS.ROOT,
                    label: t(`${ns}.regions.locations`),
                    icon: <EnvironmentOutlined />,
                    onClick: () => navigate(PATHS.LOCATIONS.ROOT),
                },
            ],
        },
        {
            key: 'settings',
            label: t(`${ns}.settings.title`),
            icon: <SettingOutlined />,
            allowedRoles: ['ROLE_ADMIN'],
            children: [
                {
                    key: 'settings-forklifts',
                    pathPrefix: PATHS.SETTINGS.UNITS,
                    label: t(`${ns}.settings.forklifts`),
                    icon: <TruckOutlined />,
                    onClick: () => navigate(PATHS.SETTINGS.UNITS),
                },
                {
                    key: 'settings-requests',
                    pathPrefix: PATHS.SETTINGS.REQUESTS,
                    label: t(`${ns}.settings.requests`),
                    icon: <FileTextOutlined />,
                    onClick: () => navigate(PATHS.SETTINGS.REQUESTS),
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

    return (
        <Menu
            mode="inline"
            items={siderMenuItems}
            defaultOpenKeys={defaultOpenKeys}
            selectedKeys={selectedKeys}
            style={{
                border: 'none',
            }}
        />
    );
};
