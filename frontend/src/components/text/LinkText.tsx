import React, { PropsWithChildren } from 'react';

import { LinkOutlined } from '@ant-design/icons';
import { Typography } from 'antd';
import { TextProps } from 'antd/es/typography/Text';
import { Link, LinkProps } from 'react-router-dom';

export interface LinkTextProps extends Pick<LinkProps, 'style' | 'target'> {
    deleted?: boolean;
    type?: TextProps['type'];
}

export const LinkText: React.FC<
    LinkTextProps & PropsWithChildren & Pick<LinkProps, 'to'>
> = ({ children, to, deleted = false, style, target, type }) => (
    <Typography.Text
        delete={deleted}
        type={deleted ? 'danger' : type}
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
