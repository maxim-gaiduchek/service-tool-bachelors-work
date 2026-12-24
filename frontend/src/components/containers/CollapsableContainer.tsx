import React, { PropsWithChildren } from 'react';

import { Collapse, CollapseProps, Typography } from 'antd';

interface CollapsableContainerProps extends Omit<
    CollapseProps,
    | 'onChange'
    | 'defaultActiveKey'
    | 'activeKey'
    | 'items'
    | 'collapsible'
    | 'size'
> {
    title?: string;
    extra?: React.ReactNode;
    defaultOpen?: boolean;
    forceRender?: boolean;
    open?: boolean;
    onOpenChange?: (open: boolean) => void;
}

export const CollapsableContainer: React.FC<
    CollapsableContainerProps & PropsWithChildren
> = ({
    title,
    extra,
    defaultOpen = true,
    forceRender,
    open,
    onOpenChange,
    children,
    ...collapseProps
}) => (
    <Collapse
        collapsible={extra ? 'header' : undefined}
        size="large"
        defaultActiveKey={defaultOpen ? 1 : undefined}
        activeKey={open ? 1 : undefined}
        onChange={
            onOpenChange
                ? (keys) => onOpenChange(keys.includes('1'))
                : undefined
        }
        items={[
            {
                key: 1,
                label: <Typography.Text strong>{title}</Typography.Text>,
                children,
                extra,
                forceRender,
            },
        ]}
        {...collapseProps}
    />
);
