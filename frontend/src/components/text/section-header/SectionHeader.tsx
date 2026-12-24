import React from 'react';

import { Typography } from 'antd';

import styles from './SectionHeader.module.scss';

interface SectionHeaderProps {
    title: React.ReactNode;
    icon?: React.ReactNode;
    extra?: React.ReactNode;
}

export const SectionHeader: React.FC<SectionHeaderProps> = ({
    title,
    icon,
    extra,
}) => (
    <div className={styles.header}>
        <Typography.Title level={4} className={styles.title}>
            {icon}
            <span>{title}</span>
        </Typography.Title>
        {extra && <div className={styles.actions}>{extra}</div>}
    </div>
);
