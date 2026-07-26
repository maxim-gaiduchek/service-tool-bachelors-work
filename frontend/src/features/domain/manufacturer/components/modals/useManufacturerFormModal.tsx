import { useManufacturerFormItems } from 'features/domain/manufacturer';
import { UnitType } from 'features/domain/unit';

import { FormProps, useFormModal, UseFormModalProps } from 'components/forms';

interface ExpectedManufacturerDto {
    unitType: UnitType;
}

export const useManufacturerFormModal = <T extends ExpectedManufacturerDto>(
    formModalProps: UseFormModalProps<T>,
) => {
    const ns = 'manufacturer.modal.form';

    const manufacturerFormItems: FormProps<T>['formItemsProps'] =
        useManufacturerFormItems<T>({
            ns,
            defaultUnitType: formModalProps.defaultValue?.unitType,
        });

    return useFormModal<T>({
        ...formModalProps,
        formProps: {
            layout: 'vertical',
            ...formModalProps.formProps,
            formItemsProps: manufacturerFormItems,
        },
    });
};
