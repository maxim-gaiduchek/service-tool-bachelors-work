import React from 'react';

import { Badge, BadgeProps } from 'antd';

import { useOpenServiceRequestsCountQuery } from 'features/domain/service-request';

export const OPEN_SERVICE_REQUESTS_OVERFLOW_COUNT = 99;

export const OpenServiceRequestsCountBadge: React.FC<
    Omit<BadgeProps, 'count'>
> = (badgeProps) => {
    const { data: count } = useOpenServiceRequestsCountQuery();
    return (
        <Badge
            count={count}
            overflowCount={OPEN_SERVICE_REQUESTS_OVERFLOW_COUNT}
            size="small"
            {...badgeProps}
        />
    );
};
