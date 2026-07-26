import React from 'react';

import { Space, Typography } from 'antd';

import { StretchedFlex } from 'components/containers';

import { PagePath, PagePathProps } from './PagePath';

interface PageHeaderProps {
    title: string;
    path?: boolean;
    pathTitle?: string;
    extra?: React.ReactNode;
    extraPath?: PagePathProps['extraPath'];
}

export const PageHeader: React.FC<PageHeaderProps> = ({
    title,
    path = false,
    pathTitle,
    extra,
    extraPath,
}) => (
    <StretchedFlex justify="space-between" byWidth>
        <Space.Compact vertical>
            <Typography.Title level={2} style={{ marginTop: 0 }}>
                {title}
            </Typography.Title>
            {path && <PagePath title={pathTitle} extraPath={extraPath} />}
        </Space.Compact>
        {extra}
    </StretchedFlex>
);
