import React, { forwardRef, PropsWithChildren } from 'react';

import { Flex, FlexProps } from 'antd';

interface ScrollableFlexProps extends FlexProps {
    verticalScroll?: boolean;
    horizontalScroll?: boolean;
}

export const ScrollableFlex = forwardRef<
    HTMLDivElement,
    PropsWithChildren<ScrollableFlexProps>
>((props, ref) => {
    const {
        children,
        style,
        verticalScroll = true,
        horizontalScroll = false,
        ...flexProps
    } = props;

    const overflowY = verticalScroll ? 'auto' : 'hidden';
    const overflowX = horizontalScroll ? 'auto' : 'hidden';

    return (
        <div
            ref={ref}
            style={{
                minWidth: 0,
                maxWidth: '100%',
                minHeight: 0,
                flex: '1 1 0',

                overflowX,
                overflowY,

                scrollbarWidth:
                    verticalScroll || horizontalScroll ? 'thin' : undefined,
                scrollbarGutter:
                    verticalScroll || horizontalScroll ? 'stable' : undefined,

                ...({ '--table-sticky-inset': '0px' } as React.CSSProperties),

                ...style,
            }}
        >
            <Flex
                {...flexProps}
                style={{
                    width: '100%',
                    height: '100%',
                }}
            >
                {children}
            </Flex>
        </div>
    );
});
