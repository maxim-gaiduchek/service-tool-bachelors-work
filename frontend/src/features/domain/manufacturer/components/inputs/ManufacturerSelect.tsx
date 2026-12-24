import React from 'react';

import { GroupOutlined } from '@ant-design/icons';
import { SelectProps } from 'antd';
import {
    manufacturersComparator,
    useManufacturersQuery,
} from 'features/domain/manufacturer';
import { UnitType, unitTypesComparator } from 'features/domain/unit';
import { useTranslation } from 'react-i18next';

import { CustomSelect, CustomSelectProps } from 'components/inputs';

interface ManufacturerSelectProps extends SelectProps<number> {
    unitTypes?: UnitType[];
}

export const ManufacturerSelect: React.FC<
    ManufacturerSelectProps & CustomSelectProps
> = ({ unitTypes = [], ...customSelectProps }) => {
    const { data: manufacturers, isLoading: loading } = useManufacturersQuery({
        unitTypes,
    });
    const { t } = useTranslation('unit');

    const manufacturerUnitTypes = manufacturers
        ?.map((manufacturer) => manufacturer.unitType)
        .sort(unitTypesComparator);
    const options: SelectProps['options'] =
        unitTypes && unitTypes.length > 1
            ? manufacturerUnitTypes?.map((unitType) => ({
                  label: t(`unitType.${unitType}`),
                  options: manufacturers
                      ?.filter(
                          (manufacturer) => manufacturer.unitType === unitType,
                      )
                      .sort(manufacturersComparator)
                      .map((manufacturer) => ({
                          value: manufacturer.id,
                          label: manufacturer.name,
                      })),
              }))
            : manufacturers
                  ?.sort(manufacturersComparator)
                  .map((manufacturer) => ({
                      value: manufacturer.id,
                      label: manufacturer.name,
                  }));

    return (
        <CustomSelect
            prefix={<GroupOutlined />}
            options={options}
            loading={loading}
            {...customSelectProps}
        />
    );
};
