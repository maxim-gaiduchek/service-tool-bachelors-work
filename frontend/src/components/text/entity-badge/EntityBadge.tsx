import React, { PropsWithChildren, ReactNode } from 'react';

import { LinkOutlined } from '@ant-design/icons';
import { Tooltip } from 'antd';
import { Link, LinkProps } from 'react-router-dom';

import { joinClassNames } from 'utils/class-names';

import styles from './EntityBadge.module.scss';

export type EntityBadgeType = 'secondary' | 'success' | 'warning' | 'danger';

export interface EntityBadgeProps extends PropsWithChildren {
    icon?: ReactNode;
    to?: LinkProps['to'];
    target?: LinkProps['target'];
    deleted?: boolean;
    type?: EntityBadgeType;
    strong?: boolean;
    ellipsis?: boolean;
    tooltip?: ReactNode;
    className?: string;
}

export const EntityBadge: React.FC<EntityBadgeProps> = ({
    icon,
    to,
    target,
    deleted = false,
    type,
    strong = false,
    ellipsis = false,
    tooltip,
    className,
    children,
}) => {
    const badgeIcon = icon ?? (to && <LinkOutlined />);
    const badgeClassName = joinClassNames(
        styles.badge,
        to && !deleted && styles.link,
        deleted && styles.deleted,
        !deleted && type && styles[type],
        strong && styles.strong,
        ellipsis && styles.ellipsis,
        className,
    );
    const content = (
        <>
            {badgeIcon && <span className={styles.icon}>{badgeIcon}</span>}
            <span className={styles.text}>{children}</span>
        </>
    );

    const badge = to ? (
        <Link to={to} target={target} className={badgeClassName}>
            {content}
        </Link>
    ) : (
        <span className={badgeClassName}>{content}</span>
    );

    if (!tooltip) {
        return badge;
    }
    return <Tooltip title={tooltip}>{badge}</Tooltip>;
};
