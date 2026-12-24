import React, { useState } from 'react';

import { CheckCircleOutlined } from '@ant-design/icons';
import { SelectProps } from 'antd';
import {
    SERVICE_REQUEST_STATUS_GROUPS,
    ServiceRequestStatusBadge,
    ServiceRequestStatusGroup,
    useServiceRequestStatusesQuery,
} from 'features/domain/service-request-status';
import { compareTranslationsMaps, useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { CustomSelect, CustomSelectProps } from 'components/inputs';

interface ServiceRequestStatusSelect {
    inline?: boolean;
    groups?: ServiceRequestStatusGroup[];
}

export const ServiceRequestStatusSelect: React.FC<
    ServiceRequestStatusSelect & CustomSelectProps
> = ({
    inline = false,
    groups = SERVICE_REQUEST_STATUS_GROUPS,
    ...selectProps
}) => {
    const { data: serviceRequestStatuses, isLoading: loading } =
        useServiceRequestStatusesQuery();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation('serviceRequestStatus');

    const normalizedStatuses = serviceRequestStatuses?.sort((a, b) =>
        compareTranslationsMaps(a.names, b.names, lang),
    );
    const options: SelectProps['options'] = groups.map((statusGroup) => ({
        label: t(`statusGroup.${statusGroup}`),
        title: t(`statusGroup.${statusGroup}`),
        options: normalizedStatuses
            ?.filter((status) => status.statusGroup === statusGroup)
            .map((status) => ({
                value: status.id,
                label: <ServiceRequestStatusBadge status={status} />,
            })),
    }));

    const [variant, setVariant] = useState<CustomSelectProps['variant']>(
        inline ? 'borderless' : 'outlined',
    );

    const handleMouseEnter = () => {
        setVariant('outlined');
    };
    const handleMouseLeave = () => {
        setVariant(inline ? 'borderless' : 'outlined');
    };

    return (
        <CustomSelect
            options={options}
            prefix={<CheckCircleOutlined />}
            loading={loading}
            variant={variant}
            onMouseEnter={handleMouseEnter}
            onMouseLeave={handleMouseLeave}
            style={{
                width: '100%',
            }}
            {...selectProps}
        />
    );
};
