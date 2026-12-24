import React from 'react';

import { GroupOutlined } from '@ant-design/icons';
import { Select, SelectProps } from 'antd';

import { UNIT_TYPES, UnitType, UnitTypeBadge } from 'features/domain/unit';

export const UnitTypeSelect: React.FC<SelectProps<UnitType>> = (
    selectProps,
) => {
    const unitTypeSelectOptions = UNIT_TYPES.map((unitType) => ({
        value: unitType,
        label: <UnitTypeBadge unitType={unitType} />,
    }));

    return (
        <Select
            prefix={<GroupOutlined />}
            options={unitTypeSelectOptions}
            {...selectProps}
        />
    );
};
