import { useEffect, useState } from 'react';

import {
    CarOutlined,
    ContactsOutlined,
    FileTextOutlined,
    HomeOutlined,
    MessageOutlined,
    SettingOutlined,
    TeamOutlined,
    ToolOutlined,
    TruckOutlined,
} from '@ant-design/icons';
import { ItemType, SubMenuType } from 'antd/es/menu/interface';
import { PATHS } from 'app/router';
import { useUser } from 'features/auth';
import { Role } from "features/domain/user";
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';

type NavigationMenuItem = ItemType & {
    allowedRoles?: Role[];
    pathPrefix: string;
};

type NavigationSubMenuItem = SubMenuType & {
    allowedRoles?: Role[];
    children: NavigationMenuItem[];
};

export const useNavigationItems = () => {
    const { user } = useUser();
    const [currentRole, setCurrentRole] = useState<Role | undefined>(undefined);

    const navigate = useNavigate();

    const { t } = useTranslation();
    const ns = 'mainLayout.navigationSider';

    const allSiderMenuItems: NavigationSubMenuItem[] = [
        {
            key: 'communications',
            label: t(`${ns}.communications.title`),
            icon: <TeamOutlined />,
            children: [
                {
                    key: 'communications-chats',
                    pathPrefix: PATHS.COMMUNICATIONS.CHATS,
                    label: t(`${ns}.communications.chats`),
                    icon: <MessageOutlined />,
                    onClick: () => navigate(PATHS.COMMUNICATIONS.CHATS),
                },
            ],
        },
        {
            key: 'service',
            label: t(`${ns}.service.title`),
            icon: <ToolOutlined />,
            allowedRoles: [
                'ROLE_ADMIN',
                'ROLE_SERVICE_COORDINATOR',
                'ROLE_SERVICE_MANAGER',
            ],
            children: [
                {
                    key: 'service-requests',
                    pathPrefix: PATHS.SERVICE.REQUESTS.ROOT,
                    label: t(`${ns}.service.requests`),
                    icon: <FileTextOutlined />,
                    onClick: () => navigate(PATHS.SERVICE.REQUESTS.ROOT),
                },
            ],
        },
        {
            key: 'companies',
            label: t(`${ns}.companies.title`),
            icon: <TeamOutlined />,
            allowedRoles: [
                'ROLE_ADMIN',
                'ROLE_SERVICE_COORDINATOR',
                'ROLE_SERVICE_MANAGER',
            ],
            children: [
                {
                    key: 'companies-root',
                    pathPrefix: PATHS.COMPANIES.ROOT,
                    label: t(`${ns}.companies.companies`),
                    icon: <HomeOutlined />,
                    onClick: () => navigate(PATHS.COMPANIES.ROOT),
                },
                {
                    key: 'companies-contacts',
                    pathPrefix: PATHS.COMPANIES.CONTACT_PEOPLE.ROOT,
                    label: t(`${ns}.companies.contacts`),
                    icon: <ContactsOutlined />,
                    onClick: () =>
                        navigate(PATHS.COMPANIES.CONTACT_PEOPLE.ROOT),
                },
            ],
        },
        {
            key: 'forklifts',
            label: t(`${ns}.forklifts.title`),
            icon: <TruckOutlined />,
            allowedRoles: [
                'ROLE_ADMIN',
                'ROLE_SERVICE_COORDINATOR',
                'ROLE_SERVICE_MANAGER',
            ],
            children: [
                {
                    key: 'forklifts-root',
                    pathPrefix: PATHS.FORKLIFTS.ROOT,
                    label: t(`${ns}.forklifts.forklifts`),
                    icon: <TruckOutlined />,
                    onClick: () => navigate(PATHS.FORKLIFTS.ROOT),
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
                    icon: <CarOutlined />,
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
    const siderMenuItems: NavigationSubMenuItem[] = allSiderMenuItems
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

    useEffect(() => {
        if (currentRole !== user?.currentRole) {
            setCurrentRole(user?.currentRole);
        }
    }, [user]); // TODO fix

    return siderMenuItems;
};
