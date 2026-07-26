import React, { ReactNode } from 'react';

import { GroupOutlined, ToolOutlined, TruckOutlined } from '@ant-design/icons';
import { Select, SelectProps } from 'antd';
import { UNIT_TYPES, UnitType } from 'features/domain/unit';
import { useTranslation } from 'react-i18next';

import { TextWithIcon } from 'components/text';

const unitTypeToIcon: Record<UnitType, ReactNode> = {
    FORKLIFT: <TruckOutlined />,
    FORKLIFT_COMPONENT: <ToolOutlined />,
};

export const UnitTypeSelect: React.FC<SelectProps<UnitType>> = (
    selectProps,
) => {
    const { t } = useTranslation();

    const unitTypeSelectOptions = UNIT_TYPES.map((unitType) => ({
        value: unitType,
        label: (
            <TextWithIcon icon={unitTypeToIcon[unitType]}>
                {t(`unitType.${unitType}`)}
            </TextWithIcon>
        ),
    }));

    return (
        <Select
            prefix={<GroupOutlined />}
            options={unitTypeSelectOptions}
            {...selectProps}
        />
    );
};
