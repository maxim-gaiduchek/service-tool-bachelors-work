import React, { PropsWithChildren } from 'react';

import { LinkOutlined } from '@ant-design/icons';
import { Typography } from 'antd';
import { Link, LinkProps } from 'react-router-dom';

interface LinkTextProps extends Pick<LinkProps, 'style' | 'target'> {
    deleted?: boolean;
}

export const LinkText: React.FC<
    LinkTextProps & PropsWithChildren & Pick<LinkProps, 'to'>
> = ({ children, to, deleted = false, style, target }) => (
    <Typography.Text
        delete={deleted}
        type={deleted ? 'danger' : undefined}
        style={{ display: 'inline-flex', alignItems: 'center' }}
    >
        <Link
            to={to}
            target={target}
            style={{
                ...style,
                display: 'inline-flex',
                alignItems: 'baseline',
                gap: 4,
                color: deleted ? 'inherit' : undefined,
                textDecoration: 'inherit',
            }}
        >
            <LinkOutlined
                style={{
                    fontSize: '0.9em',
                    transform: 'translateY(1px)',
                    flexShrink: 0,
                }}
            />
            {children}
        </Link>
    </Typography.Text>
);
