import React, { PropsWithChildren } from 'react';

import { Space } from 'antd';

export const TableActions: React.FC<PropsWithChildren> = ({ children }) => (
    <Space>{children}</Space>
);
