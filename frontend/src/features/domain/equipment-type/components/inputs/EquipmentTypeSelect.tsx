import React from 'react';

import { ToolOutlined } from '@ant-design/icons';
import { SelectProps } from 'antd';
import {
    equipmentTypesComparator,
    useEquipmentTypesQuery,
} from 'features/domain/equipment-type';
import { UnitType, unitTypesComparator } from 'features/domain/unit';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { CustomSelect, CustomSelectProps } from 'components/inputs';

interface EquipmentTypeSelectProps {
    unitTypes?: UnitType[];
}

export const EquipmentTypeSelect: React.FC<
    EquipmentTypeSelectProps & CustomSelectProps
> = ({ unitTypes = [], ...customSelectProps }) => {
    const { data: equipmentTypes, isLoading: loading } = useEquipmentTypesQuery(
        {
            unitTypes,
        },
    );
    const { t } = useTranslation('unit');
    const { lang } = useLanguageConfig();

    const equipmentTypeUnitTypes = equipmentTypes
        ?.map((equipmentType) => equipmentType.unitType)
        .sort(unitTypesComparator);
    const options: SelectProps['options'] =
        unitTypes && unitTypes.length > 1
            ? equipmentTypeUnitTypes?.map((unitType) => ({
                  label: t(`unitType.${unitType}`),
                  options: equipmentTypes
                      ?.filter(
                          (equipmentType) =>
                              equipmentType.unitType === unitType,
                      )
                      .sort((a, b) => equipmentTypesComparator(a, b, lang))
                      .map((equipmentType) => ({
                          value: equipmentType.id,
                          label: fetchTranslationOrFallback(
                              equipmentType.names,
                              lang,
                          ),
                      })),
              }))
            : equipmentTypes
                  ?.sort((a, b) => equipmentTypesComparator(a, b, lang))
                  .map((equipmentType) => ({
                      value: equipmentType.id,
                      label: fetchTranslationOrFallback(
                          equipmentType.names,
                          lang,
                      ),
                  }));

    return (
        <CustomSelect
            prefix={<ToolOutlined />}
            options={options}
            loading={loading}
            {...customSelectProps}
        />
    );
};
