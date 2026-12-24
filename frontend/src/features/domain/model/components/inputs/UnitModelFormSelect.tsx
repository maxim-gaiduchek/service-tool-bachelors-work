import React, { ComponentProps } from 'react';

import { Form } from 'antd';

import { isIdDto } from 'features/common';

import { ModelCreatableSelect } from 'features/domain/model';

interface UnitModelFormSelectProps extends Omit<
    ComponentProps<typeof ModelCreatableSelect>,
    'manufacturerId'
> {
    manufacturerField?: string;
}

export const UnitModelFormSelect: React.FC<UnitModelFormSelectProps> = ({
    unitType,
    manufacturerField = 'manufacturer',
    ...selectProps
}) => {
    const form = Form.useFormInstance();
    const manufacturer = Form.useWatch<unknown>(manufacturerField, form);
    const manufacturerId = isIdDto(manufacturer) ? manufacturer.id : undefined;

    return (
        <ModelCreatableSelect
            createButtonPlacement="top"
            {...selectProps}
            unitType={unitType}
            manufacturerId={manufacturerId}
            disabled={!manufacturerId || selectProps.disabled}
        />
    );
};
