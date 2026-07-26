import React, { PropsWithChildren, ReactNode } from 'react';

import { Space, Typography } from 'antd';
import { TitleProps } from 'antd/es/typography/Title';

interface TitleWithIconProps {
    icon?: ReactNode;
}

export const TitleWithIcon: React.FC<
    PropsWithChildren & TitleWithIconProps & TitleProps
> = ({ icon, children, ...titleProps }) => (
    <Typography.Title
        {...titleProps}
        style={{
            display: 'inline-block',
            marginTop: 0,
            ...titleProps.style,
        }}
    >
        <Space
            align="center"
            style={{
                display: 'inline-flex',
                gap: (7 - (titleProps.level ?? 1)) * 2,
            }}
        >
            {icon}
            {children}
        </Space>
    </Typography.Title>
);
