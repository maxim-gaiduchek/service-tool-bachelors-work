import React, { type PropsWithChildren } from 'react';

import { Flex, FlexProps } from 'antd';

interface ViewportProps {
    fullScreen?: boolean;
}
export type CenteredLayoutProps = ViewportProps &
    PropsWithChildren &
    Pick<FlexProps, 'style' | 'className'>;

export const CenteredLayout: React.FC<CenteredLayoutProps> = ({
    children,
    fullScreen = false,
    style,
}) => {
    const sizes = fullScreen
        ? { width: '100vw', height: '100vh' }
        : { width: '100%', height: '100%' };
    return (
        <Flex
            justify="center"
            align="center"
            style={{
                flex: 1,
                ...sizes,
                ...style,
            }}
        >
            {children}
        </Flex>
    );
};
