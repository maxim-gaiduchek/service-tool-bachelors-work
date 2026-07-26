import React, { PropsWithChildren } from 'react';

import { Card, CardProps, Space, theme } from 'antd';

import { InfoList, InfoListProps } from './InfoList';

export interface InfoCardProps extends Omit<CardProps, 'title'> {
    title?: React.ReactNode;
    icon?: React.ReactNode;
    cardExtra?: React.ReactNode;
    listItems?: InfoListProps['items'];
}

export const InfoCard: React.FC<InfoCardProps & PropsWithChildren> = ({
    title,
    icon,
    cardExtra,
    listItems = [],
    children,
    ...cardProps
}) => {
    const { style, ...props } = cardProps;
    const { token } = theme.useToken();

    const cardTitle = (title || icon) && (
        <Space>
            {icon}
            {title}
        </Space>
    );

    return (
        <Card
            title={cardTitle}
            style={{
                boxShadow: token.boxShadowSecondary,
                width: '100%',
                ...style,
            }}
            extra={cardExtra}
            {...props}
        >
            {listItems && <InfoList items={listItems} />}
            {children}
        </Card>
    );
};
