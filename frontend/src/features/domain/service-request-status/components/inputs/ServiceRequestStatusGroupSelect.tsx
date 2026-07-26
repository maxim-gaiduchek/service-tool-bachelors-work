import React from 'react';

import { GroupOutlined } from '@ant-design/icons';
import { Select, SelectProps } from 'antd';
import {
    SERVICE_REQUEST_STATUS_GROUPS,
    ServiceRequestStatusBadge,
} from 'features/domain/service-request-status';

export const ServiceRequestStatusGroupSelect: React.FC<SelectProps> = (
    selectProps,
) => {
    const options: SelectProps['options'] = SERVICE_REQUEST_STATUS_GROUPS.map(
        (group) => ({
            value: group,
            label: <ServiceRequestStatusBadge statusGroup={group} />,
        }),
    );
    return (
        <Select prefix={<GroupOutlined />} options={options} {...selectProps} />
    );
};
