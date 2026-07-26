import React, { ReactNode } from 'react';

import { Space, Typography } from 'antd';

interface InfoListItem {
    icon?: ReactNode;
    title: ReactNode;
    value: ReactNode;
}

export interface InfoListProps {
    items: InfoListItem[];
    columnGap?: number;
    rowGap?: number;
}

export const InfoList: React.FC<InfoListProps> = ({
    items,
    columnGap = 12,
    rowGap = 8,
}) => (
    <div
        style={{
            display: 'grid',
            gridTemplateColumns: 'max-content auto',
            columnGap,
            rowGap,
            alignItems: 'start',
            width: '100%',
        }}
    >
        {items.map((item) => (
            <>
                <Space size="small" align="start">
                    {item.icon}
                    <Typography.Text strong>{item.title}</Typography.Text>
                </Space>
                <Typography.Text>{item.value}</Typography.Text>
            </>
        ))}
    </div>
);
