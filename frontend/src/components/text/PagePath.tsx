import React, { useMemo } from 'react';

import { HomeOutlined } from '@ant-design/icons';
import { Breadcrumb, BreadcrumbProps } from 'antd';
import { PATHS } from "app/router";
import { useTranslation } from 'react-i18next';
import { useLocation, useNavigate } from 'react-router-dom';

type BreadcrumbItem = NonNullable<BreadcrumbProps['items']>[number];

interface PagePathItem {
    path?: string;
    translationPath?: string;
    linkTo?: string;
    render?: (title: string) => BreadcrumbItem;
    children?: PagePathItem[];
}

const config: PagePathItem[] = [
    {
        path: 'users',
        translationPath: 'pagePath.users.title',
        linkTo: PATHS.USERS.ROOT,
    },
    {
        path: 'communications',
        translationPath: 'pagePath.communications.title',
        children: [
            {
                path: 'chats',
                translationPath: 'pagePath.communications.chats.title',
                linkTo: PATHS.COMMUNICATIONS.CHATS.ROOT,
            },
        ],
    },
    {
        path: 'service',
        translationPath: 'pagePath.service.title',
        children: [
            {
                path: 'requests',
                translationPath: 'pagePath.service.requests.title',
                linkTo: PATHS.SERVICE.REQUESTS.ROOT,
            },
            {
                path: 'workers',
                translationPath: 'pagePath.service.workers.title',
                linkTo: PATHS.SERVICE.WORKERS.ROOT,
            },
        ],
    },
    {
        path: 'forklifts',
        translationPath: 'pagePath.forklifts.title',
        linkTo: PATHS.FORKLIFTS.ROOT,
        children: [
            {
                path: 'attachments',
                translationPath: 'pagePath.forklifts.attachments.title',
                linkTo: PATHS.FORKLIFTS.ATTACHMENTS.ROOT,
            },
        ],
    },
    {
        path: 'companies',
        translationPath: 'pagePath.companies.title',
        linkTo: PATHS.COMPANIES.ROOT,
        children: [
            {
                path: 'contact-people',
                translationPath: 'pagePath.companies.contactPeople.title',
                linkTo: PATHS.COMPANIES.CONTACT_PEOPLE.ROOT,
            },
            {
                path: 'contracts',
                translationPath: 'pagePath.companies.contracts.title',
                linkTo: PATHS.COMPANIES.CONTRACTS.ROOT,
            },
        ],
    },
    {
        path: 'regions',
        translationPath: 'pagePath.regions.title',
        linkTo: PATHS.REGIONS.ROOT,
    },
    {
        path: 'locations',
        translationPath: 'pagePath.locations.title',
        linkTo: PATHS.LOCATIONS.ROOT,
    },
    {
        path: 'settings',
        translationPath: 'pagePath.settings.title',
        children: [
            {
                path: 'units',
                translationPath: 'pagePath.settings.units.title',
                linkTo: PATHS.SETTINGS.UNITS,
            },
            {
                path: 'requests',
                translationPath: 'pagePath.settings.requests.title',
                linkTo: PATHS.SETTINGS.REQUESTS,
            },
        ],
    },
];

const findConfigItem = (
    segment: string,
    items: PagePathItem[] | undefined,
): PagePathItem | undefined => {
    if (!items) {
        return undefined;
    }
    return items.find((item) => item.path === segment);
};

export interface PagePathProps {
    title?: string;
    extraPath?: PagePathItem[];
}

export const PagePath: React.FC<PagePathProps> = ({
    title,
    extraPath = [],
}) => {
    const { t } = useTranslation();
    const location = useLocation();
    const navigate = useNavigate();

    const items = useMemo<BreadcrumbProps['items']>(() => {
        const segments = location.pathname.split('/').filter(Boolean);

        const result: BreadcrumbItem[] = [
            {
                title: <HomeOutlined />,
                href: PATHS.ROOT,
                onClick: (e) => {
                    e.preventDefault();
                    navigate(PATHS.ROOT);
                },
            },
        ];

        let currentConfigLevel = config;

        segments.forEach((segment, index, { length }) => {
            const item = findConfigItem(segment, currentConfigLevel);

            if (!item) {
                return;
            }

            const isLastSegment = index === length - 1;
            const breadcrumbItem: BreadcrumbItem = {
                title: item.translationPath ? t(item.translationPath) : segment,
            };

            if (!isLastSegment && item.linkTo) {
                breadcrumbItem.href = item.linkTo;
                breadcrumbItem.onClick = (e) => {
                    e.preventDefault();
                    navigate(item.linkTo!);
                };
            }

            result.push(breadcrumbItem);

            currentConfigLevel = item.children ?? [];
        });

        if (title) {
            result.push({
                title,
            });
        }

        if (extraPath.length > 0) {
            result.push(
                ...extraPath.map((item, index) => {
                    const isLast = index === extraPath.length - 1;

                    const breadcrumbItem: BreadcrumbItem = {
                        title: item.translationPath
                            ? t(item.translationPath)
                            : (item.path ?? ''),
                    };

                    if (!isLast && item.linkTo) {
                        breadcrumbItem.href = item.linkTo;
                        breadcrumbItem.onClick = (e) => {
                            e.preventDefault();
                            navigate(item.linkTo!);
                        };
                    }

                    return breadcrumbItem;
                }),
            );
        }

        return result;
    }, [location.pathname, navigate, t, title, extraPath]);

    return <Breadcrumb items={items} />;
};
