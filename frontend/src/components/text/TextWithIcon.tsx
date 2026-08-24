import React, { PropsWithChildren, ReactNode } from 'react';

import { Space, Typography } from 'antd';
import { TextProps } from 'antd/es/typography/Text';

interface BaseTextWithIconProps {
    icon: ReactNode | undefined;
}

type TextWithIconProps = BaseTextWithIconProps & PropsWithChildren & TextProps;

export const TextWithIcon: React.FC<TextWithIconProps> = ({
    icon,
    children,
    style,
    className,
    ...textProps
}) => (
    <Space
        align="center"
        style={{
            display: 'inline-flex',
            gap: 4,
        }}
        className={className}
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
