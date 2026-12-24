import React from 'react';

import { useTranslation } from 'react-i18next';

import { EntityBadge, EntityBadgeProps } from 'components/text';

import { ServiceRequestDto } from 'features/domain/service-request';

interface ServiceRequestBadgePropsWithRequestDto {
    request: ServiceRequestDto;
}

interface ServiceRequestBadgePropsWithRequestId {
    requestId?: number;
}

type BaseServiceRequestBadgeProps =
    | ServiceRequestBadgePropsWithRequestDto
    | ServiceRequestBadgePropsWithRequestId;

type ServiceRequestBadgeProps = BaseServiceRequestBadgeProps &
    EntityBadgeProps & {
        withPrefix?: boolean;
    };

export const ServiceRequestBadge: React.FC<ServiceRequestBadgeProps> = ({
    withPrefix = true,
    children,
    ...props
}) => {
    const requestId = 'request' in props ? props.request.id : props.requestId;
    const { t } = useTranslation('serviceRequest');

    let content;
    if (children) {
        content = children;
    } else if (requestId) {
        content = t(withPrefix ? 'nameWithId' : 'id', {
            id: requestId,
        });
    } else {
        content = t('name', { count: 1 });
    }

    return <EntityBadge {...props}>{content}</EntityBadge>;
};
