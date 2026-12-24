import React, { ComponentProps } from 'react';

import { Form } from 'antd';

import { CustomSelectSingleProps } from 'components/inputs';

import { IdDto } from 'features/common';

import { ManufacturerSelect } from 'features/domain/manufacturer';
import { UnitType } from 'features/domain/unit';

interface UnitManufacturerFormSelectProps extends Omit<
    CustomSelectSingleProps,
    'multiple' | 'valueType'
> {
    unitType: UnitType;
    modelField?: string;
}

export const UnitManufacturerFormSelect: React.FC<
    UnitManufacturerFormSelectProps
> = ({ unitType, modelField = 'model', onChange, ...selectProps }) => {
    const form = Form.useFormInstance();

    const manufacturerSelectProps = {
        ...selectProps,
        valueType: 'idDto',
        unitTypes: [unitType],
        onChange: (value: number | IdDto | undefined) => {
            form.setFieldValue(modelField, undefined);
            onChange?.(value);
        },
    } as ComponentProps<typeof ManufacturerSelect>;

    return <ManufacturerSelect {...manufacturerSelectProps} />;
};
