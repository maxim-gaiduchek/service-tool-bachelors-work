import React, { PropsWithChildren } from 'react';

import { Flex, FlexProps } from 'antd';

interface StretchedFlexProps extends FlexProps {
    byWidth?: boolean;
    byHeight?: boolean;
}

export const StretchedFlex: React.FC<
    PropsWithChildren & StretchedFlexProps
> = ({ children, style, byWidth, byHeight, ...flexProps }) => (
    <Flex
        {...flexProps}
        style={{
            ...(byWidth && { width: '100%' }),
            ...(byHeight && { height: '100%' }),
            ...style,
        }}
    >
        {children}
    </Flex>
);
