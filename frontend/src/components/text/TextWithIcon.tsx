import React, { PropsWithChildren, ReactNode } from 'react';

import { Space, Typography } from 'antd';
import { TextProps } from 'antd/es/typography/Text';

interface TextWithIconProps {
    icon: ReactNode | undefined;
}

export const TextWithIcon: React.FC<
    PropsWithChildren & TextWithIconProps & TextProps
> = ({ icon, children, style, ...textProps }) => (
    <Space
        align="center"
        style={{
            display: 'inline-flex',
            gap: 4,
        }}
    >
        {icon}
        <Typography.Text
            style={{
                color: 'inherit',
                ...style,
            }}
            {...textProps}
        >
            {children}
        </Typography.Text>
    </Space>
);
