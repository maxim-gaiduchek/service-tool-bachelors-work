import React, { useMemo } from 'react';

import { HomeOutlined, LeftOutlined, RightOutlined } from '@ant-design/icons';
import { Breadcrumb, BreadcrumbProps, Button } from 'antd';
import { PATHS } from 'app/router/paths';
import { useTranslation } from 'react-i18next';
import { useLocation, useNavigate } from 'react-router-dom';

import { joinClassNames } from 'utils/class-names';
import { isPlainLeftClick } from 'utils/events';

import { useUser } from 'features/auth';
import { useNavigationHistory } from 'features/navigation';

import { buildUserProfilePath } from 'features/domain/user';

import styles from './PagePath.module.scss';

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
        path: 'trucks',
        translationPath: 'pagePath.trucks.title',
        linkTo: PATHS.TRUCKS.ROOT,
        children: [
            {
                path: 'attachments',
                translationPath: 'pagePath.trucks.attachments.title',
                linkTo: PATHS.TRUCKS.ATTACHMENTS.ROOT,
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
    className?: string;
}

export const PagePath: React.FC<PagePathProps> = ({
    title,
    extraPath = [],
    className,
}) => {
    const { t } = useTranslation('layout');
    const location = useLocation();
    const navigate = useNavigate();
    const { canGoBack, canGoForward, goBack, goForward } =
        useNavigationHistory();
    const { user } = useUser();
    const homePath = user
        ? buildUserProfilePath(user.id, [user.currentRole])
        : PATHS.AUTH.LOGIN;

    const items = useMemo<BreadcrumbProps['items']>(() => {
        const segments = location.pathname.split('/').filter(Boolean);

        const result: BreadcrumbItem[] = [
            {
                title: <HomeOutlined />,
                href: homePath,
                onClick: (e) => {
                    if (!isPlainLeftClick(e)) {
                        return;
                    }
                    e.preventDefault();
                    navigate(homePath, {
                        replace: location.pathname === homePath,
                    });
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
                    if (!isPlainLeftClick(e)) {
                        return;
                    }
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
                            if (!isPlainLeftClick(e)) {
                                return;
                            }
                            e.preventDefault();
                            navigate(item.linkTo!);
                        };
                    }

                    return breadcrumbItem;
                }),
            );
        }

        return result;
    }, [location.pathname, navigate, t, title, extraPath, homePath]);

    return (
        <div className={joinClassNames(styles.path, className)}>
            <div className={styles.arrows}>
                <Button
                    type="text"
                    size="small"
                    className={styles.arrow}
                    icon={<LeftOutlined />}
                    aria-label={t('pagePath.back')}
                    disabled={!canGoBack}
                    onClick={goBack}
                />
                <Button
                    type="text"
                    size="small"
                    className={styles.arrow}
                    icon={<RightOutlined />}
                    aria-label={t('pagePath.forward')}
                    disabled={!canGoForward}
                    onClick={goForward}
                />
            </div>
            <Breadcrumb items={items} className={styles.breadcrumb} />
        </div>
    );
};
