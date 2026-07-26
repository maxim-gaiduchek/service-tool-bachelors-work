import React from 'react';

import { GlobalOutlined } from '@ant-design/icons';
import { useRegionsQuery } from 'features/domain/region';

import { CustomSelect, CustomSelectProps } from 'components/inputs';
import { DeletedStatus } from 'components/text';

export const RegionSelect: React.FC<CustomSelectProps> = ({
    loading,
    ...selectProps
}) => {
    const { data: regions, isLoading: regionsLoading } = useRegionsQuery();

    const options = regions
        ?.sort((a, b) => a.name.localeCompare(b.name))
        .map((region) => ({
            value: region.id,
            label: (
                <DeletedStatus deleted={region.deleted}>
                    {region.name}
                </DeletedStatus>
            ),
        }));

    return (
        <CustomSelect
            prefix={<GlobalOutlined />}
            options={options}
            loading={regionsLoading || loading}
            {...selectProps}
        />
    );
};
