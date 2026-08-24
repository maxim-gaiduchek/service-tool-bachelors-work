import React, { PropsWithChildren } from 'react';

import { Typography } from 'antd';
import { TextProps } from 'antd/es/typography/Text';

export type StrongTextProps = Omit<TextProps, 'strong'> & PropsWithChildren;

export const StrongText: React.FC<StrongTextProps> = ({
    children,
    ...textProps
}) => (
    <Typography.Text strong ellipsis {...textProps}>
        {children}
    </Typography.Text>
);
