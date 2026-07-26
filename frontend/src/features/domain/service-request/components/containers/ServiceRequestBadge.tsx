import React from 'react';

import { Typography } from 'antd';
import { PATHS } from 'app/router';
import { ServiceRequestDto } from 'features/domain/service-request';

import { LinkText } from 'components/text';

interface ServiceRequestBadgePropsWithRequestDto {
    request: ServiceRequestDto;
}

interface ServiceRequestBadgePropsWithRequestId {
    requestId: number;
}

type ServiceRequestBadgeProps =
    | ServiceRequestBadgePropsWithRequestDto
    | ServiceRequestBadgePropsWithRequestId;

interface ServiceRequestBadgeExtraProps {
    withLink?: boolean;
}

export const ServiceRequestBadge: React.FC<
    ServiceRequestBadgeProps & ServiceRequestBadgeExtraProps
> = ({ withLink = false, ...props }) => {
    const requestId = 'request' in props ? props.request.id : props.requestId;

    const content = <Typography.Text>#{requestId}</Typography.Text>;

    if (!withLink) {
        return content;
    }

    return (
        <LinkText to={PATHS.SERVICE.REQUESTS.DETAIL(requestId)}>
            {content}
        </LinkText>
    );
};
