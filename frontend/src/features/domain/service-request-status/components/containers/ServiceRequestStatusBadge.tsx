import React from 'react';

import { FireOutlined } from '@ant-design/icons';
import { theme, Tooltip } from 'antd';
import {
    ServiceRequestStatusDto,
    ServiceRequestStatusGroupWithUndefined,
} from 'features/domain/service-request-status/index';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { TextWithIcon } from 'components/text';

import { useServiceRequestStatusGroupIcons } from './useServiceRequestStatusGroupIcons';

interface ServiceRequestStatusBadgeProps {
    statusGroup?: ServiceRequestStatusGroupWithUndefined;
    status?: ServiceRequestStatusDto;
}

export const ServiceRequestStatusBadge: React.FC<
    ServiceRequestStatusBadgeProps
> = ({ statusGroup = 'UNDEFINED', status }) => {
    const icons = useServiceRequestStatusGroupIcons();
    const { token } = theme.useToken();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation();

    const group = status?.statusGroup ?? statusGroup;
    const tooltipTitle = status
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
        <Tooltip title={tooltipTitle}>
            <TextWithIcon ellipsis icon={icon} delete={status?.deleted}>
                {content}
            </TextWithIcon>
        </Tooltip>
    );
};
