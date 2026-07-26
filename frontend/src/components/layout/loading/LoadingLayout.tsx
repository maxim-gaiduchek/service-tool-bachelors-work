import React from 'react';

import { Spin, SpinProps } from 'antd';

import { CenteredLayout, CenteredLayoutProps } from 'components/layout';

export const LoadingLayout: React.FC<
    CenteredLayoutProps & Pick<SpinProps, 'size'>
> = ({ size = 'large', ...layoutProps }) => (
    <CenteredLayout {...layoutProps}>
        <Spin size={size} />
    </CenteredLayout>
);
