import React from 'react';

import { TagOutlined } from '@ant-design/icons';
import { SelectProps } from 'antd';

import { CustomSelect, CustomSelectProps } from 'components/inputs';

import { ManufacturerDto } from 'features/domain/manufacturer';
import {
    ModelDto,
    modelsComparator,
    useModelsQuery,
} from 'features/domain/model';
import { UnitType } from 'features/domain/unit';

interface ModelSelectProps {
    manufacturerIds?: number[];
    unitTypes?: UnitType[];
    extraOptions?: NonNullable<SelectProps['options']>;
}

const toOption = (model: ModelDto) => ({
    value: model.id,
    label: model.name,
});

const toManufacturers = (models: ModelDto[]): ManufacturerDto[] =>
    models
        .map((model) => model.manufacturer)
        .filter(
            (manufacturer, index, manufacturers) =>
                manufacturers.findIndex((m) => m.id === manufacturer.id) ===
                index,
        )
        .sort((a, b) => a.name.localeCompare(b.name));

export const ModelSelect: React.FC<ModelSelectProps & CustomSelectProps> = ({
    manufacturerIds,
    unitTypes,
    extraOptions = [],
    ...customSelectProps
}) => {
    const { data: models = [], isLoading: loading } = useModelsQuery({
        manufacturerIds,
        unitTypes,
    });

    const sortedModels = [...models].sort(modelsComparator);
    const options: NonNullable<SelectProps['options']> =
        manufacturerIds?.length === 1
            ? sortedModels.map(toOption)
            : toManufacturers(sortedModels).map((manufacturer) => ({
                  label: manufacturer.name,
                  options: sortedModels
                      .filter(
                          (model) => model.manufacturer.id === manufacturer.id,
                      )
                      .map(toOption),
              }));

    return (
        <CustomSelect
            prefix={<TagOutlined />}
            options={[...extraOptions, ...options]}
            loading={loading}
            showSearch={{ optionFilterProp: 'label' }}
            {...customSelectProps}
        />
    );
};
