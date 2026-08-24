import React, { PropsWithChildren } from 'react';

import { Typography } from 'antd';
import { TextProps } from 'antd/es/typography/Text';
import { ServiceRequestDto } from 'features/domain/service-request';
import { useTranslation } from 'react-i18next';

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
    PropsWithChildren &
    TextProps & {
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
        content = t('name');
    }

    return <Typography.Text {...props}>{content}</Typography.Text>;
};
