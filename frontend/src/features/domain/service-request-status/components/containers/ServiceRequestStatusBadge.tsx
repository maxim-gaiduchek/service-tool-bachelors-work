import React from 'react';

import { FireOutlined } from '@ant-design/icons';
import { theme } from 'antd';
import { useTranslation } from 'react-i18next';

import { EntityBadge, EntityBadgeProps } from 'components/text';

import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';

import {
    ServiceRequestStatusDto,
    ServiceRequestStatusGroupWithUndefined,
} from 'features/domain/service-request-status';

import { useServiceRequestStatusGroupIcons } from './useServiceRequestStatusGroupIcons';

interface ServiceRequestStatusBadgeProps extends Omit<
    EntityBadgeProps,
    'icon' | 'deleted' | 'tooltip' | 'children'
> {
    statusGroup?: ServiceRequestStatusGroupWithUndefined;
    status?: Pick<ServiceRequestStatusDto, 'names'> &
        Partial<Omit<ServiceRequestStatusDto, 'names'>>;
}

export const ServiceRequestStatusBadge: React.FC<
    ServiceRequestStatusBadgeProps
> = ({ statusGroup = 'UNDEFINED', status, ...badgeProps }) => {
    const icons = useServiceRequestStatusGroupIcons();
    const { token } = theme.useToken();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation('serviceRequestStatus');

    const group = status?.statusGroup ?? statusGroup;
    const tooltip = status
        ? fetchTranslationOrFallback(status.descriptions, lang)
        : undefined;
    const content = status?.names
        ? fetchTranslationOrFallback(status.names, lang)
        : t(`statusGroup.${group}`);
    const icon = (
        <>
            {icons[group]}
            {status?.emergencyFlag && (
                <FireOutlined style={{ color: token.colorError }} />
            )}
        </>
    );

    return (
        <EntityBadge
            icon={icon}
            deleted={status?.deleted}
            tooltip={tooltip}
            {...badgeProps}
        >
            {content}
        </EntityBadge>
    );
};
