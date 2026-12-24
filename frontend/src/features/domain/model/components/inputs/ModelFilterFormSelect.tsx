import React from 'react';

import { Form } from 'antd';

import { CustomSelectMultipleProps } from 'components/inputs';

import { ModelSelect } from 'features/domain/model';
import { UnitType } from 'features/domain/unit';

interface ModelFilterFormSelectProps extends Omit<
    CustomSelectMultipleProps,
    'multiple' | 'valueType'
> {
    unitType: UnitType;
    manufacturerIdsField?: string;
}

export const ModelFilterFormSelect: React.FC<ModelFilterFormSelectProps> = ({
    unitType,
    manufacturerIdsField = 'manufacturerIds',
    ...selectProps
}) => {
    const form = Form.useFormInstance();
    const manufacturerIds = Form.useWatch<number[] | undefined>(
        manufacturerIdsField,
        form,
    );

    return (
        <ModelSelect
            {...selectProps}
            multiple
            unitTypes={[unitType]}
            manufacturerIds={
                manufacturerIds?.length ? manufacturerIds : undefined
            }
        />
    );
};
