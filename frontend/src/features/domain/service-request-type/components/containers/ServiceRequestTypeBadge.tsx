import React from 'react';

import { FireOutlined } from '@ant-design/icons';
import { theme, Tooltip } from 'antd';
import { ServiceRequestTypeDto } from 'features/domain/service-request-type';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';

import { TextWithIcon } from 'components/text';

interface ServiceRequestTypeBadgeProps {
    type?: ServiceRequestTypeDto;
}

export const ServiceRequestTypeBadge: React.FC<
    ServiceRequestTypeBadgeProps
> = ({ type }) => {
    const { token } = theme.useToken();
    const { lang } = useLanguageConfig();

    const tooltipTitle = type
        ? fetchTranslationOrFallback(type.descriptions, lang)
        : undefined;
    const content = type?.names
        ? fetchTranslationOrFallback(type.names, lang)
        : undefined;
    const icon = type?.emergencyFlag ? (
        <FireOutlined style={{ color: token.colorError }} />
    ) : undefined;

    return (
        <Tooltip title={tooltipTitle}>
            <TextWithIcon icon={icon} delete={type?.deleted}>
                {content}
            </TextWithIcon>
        </Tooltip>
    );
};
