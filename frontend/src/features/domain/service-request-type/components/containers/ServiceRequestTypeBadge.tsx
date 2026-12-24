import React from 'react';

import { FireOutlined } from '@ant-design/icons';
import { theme } from 'antd';

import { EntityBadge, EntityBadgeProps } from 'components/text';

import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';

import { ServiceRequestTypeDto } from 'features/domain/service-request-type';

interface ServiceRequestTypeBadgeProps extends Omit<
    EntityBadgeProps,
    'icon' | 'deleted' | 'tooltip' | 'type' | 'children'
> {
    type?: Pick<ServiceRequestTypeDto, 'names'> &
        Partial<Omit<ServiceRequestTypeDto, 'names'>>;
}

export const ServiceRequestTypeBadge: React.FC<
    ServiceRequestTypeBadgeProps
> = ({ type, ...badgeProps }) => {
    const { token } = theme.useToken();
    const { lang } = useLanguageConfig();

    const tooltip = type
        ? fetchTranslationOrFallback(type.descriptions, lang)
        : undefined;
    const content = type?.names
        ? fetchTranslationOrFallback(type.names, lang)
        : undefined;
    const icon = type?.emergencyFlag ? (
        <FireOutlined style={{ color: token.colorError }} />
    ) : undefined;

    return (
        <EntityBadge
            icon={icon}
            deleted={type?.deleted}
            tooltip={tooltip}
            {...badgeProps}
        >
            {content}
        </EntityBadge>
    );
};
