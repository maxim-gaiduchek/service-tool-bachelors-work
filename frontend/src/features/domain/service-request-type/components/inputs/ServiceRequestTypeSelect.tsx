import React from 'react';

import { AppstoreOutlined } from '@ant-design/icons';
import { SelectProps } from 'antd';
import {
    ServiceRequestTypeBadge,
    useServiceRequestTypesQuery,
} from 'features/domain/service-request-type';
import { compareTranslationsMaps, useLanguageConfig } from 'features/lang';

import { CustomSelect, CustomSelectProps } from 'components/inputs';

export const ServiceRequestTypeSelect: React.FC<CustomSelectProps> = (
    selectProps,
) => {
    const { data: serviceRequestTypes, isLoading: loading } =
        useServiceRequestTypesQuery();

    const { lang } = useLanguageConfig();

    const sortedTypes = serviceRequestTypes?.sort((a, b) =>
        compareTranslationsMaps(a.names, b.names, lang),
    );
    const options: SelectProps['options'] = sortedTypes?.map((type) => ({
        value: type.id,
        label: <ServiceRequestTypeBadge type={type} />,
    }));

    return (
        <CustomSelect
            options={options}
            prefix={<AppstoreOutlined />}
            loading={loading}
            {...selectProps}
        />
    );
};
