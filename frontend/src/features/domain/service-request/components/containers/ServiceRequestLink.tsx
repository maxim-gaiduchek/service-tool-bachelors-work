import React, { PropsWithChildren } from 'react';

import { PATHS } from 'app/router/paths';
import { useTranslation } from 'react-i18next';

import { EntityBadge, EntityBadgeProps } from 'components/text';

import { ServiceRequestDto } from 'features/domain/service-request';

interface ServiceRequestLinkPropsWithRequestDto {
    request: ServiceRequestDto;
}

interface ServiceRequestLinkPropsWithRequestId {
    requestId: number;
}

type BaseServiceRequestLinkProps =
    | ServiceRequestLinkPropsWithRequestDto
    | ServiceRequestLinkPropsWithRequestId;

type ServiceRequestLinkProps = BaseServiceRequestLinkProps &
    PropsWithChildren &
    EntityBadgeProps & {
        withPrefix?: boolean;
    };

export const ServiceRequestLink: React.FC<ServiceRequestLinkProps> = ({
    withPrefix = true,
    children,
    ...props
}) => {
    const requestId = 'request' in props ? props.request.id : props.requestId;
    const { t } = useTranslation('serviceRequest');

    const content =
        children ??
        t(withPrefix ? 'nameWithId' : 'id', {
            id: requestId,
        });

    return (
        <EntityBadge to={PATHS.SERVICE.REQUESTS.DETAIL(requestId)} {...props}>
            {content}
        </EntityBadge>
    );
};
