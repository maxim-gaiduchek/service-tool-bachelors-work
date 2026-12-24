import React from 'react';

import { Typography } from 'antd';

import { PagePath, PagePathProps } from 'components/text/page-path';

import styles from './PageHeader.module.scss';

interface PageHeaderProps {
    title: string;
    path?: boolean;
    pathTitle?: string;
    extra?: React.ReactNode;
    extraPath?: PagePathProps['extraPath'];
}

export const PageHeader: React.FC<PageHeaderProps> = ({
    title,
    path = false,
    pathTitle,
    extra,
    extraPath,
}) => (
    <div className={styles.header}>
        <Typography.Title level={2} className={styles.title}>
            {title}
        </Typography.Title>
        {path && (
            <PagePath
                title={pathTitle}
                extraPath={extraPath}
                className={styles.path}
            />
        )}
        {extra && <div className={styles.actions}>{extra}</div>}
    </div>
);
