import { useEquipmentTypeFormItems } from 'features/domain/equipment-type';
import { UnitType } from 'features/domain/unit';

import { FormProps, useFormModal, UseFormModalProps } from 'components/forms';

interface ExpectedEquipmentTypeDto {
    unitType: UnitType;
}

export const useEquipmentTypeFormModal = <T extends ExpectedEquipmentTypeDto>(
    formModalProps: UseFormModalProps<T>,
) => {
    const ns = 'equipmentType:modal.form';

    const equipmentTypeFormItems: FormProps<T>['formItemsProps'] =
        useEquipmentTypeFormItems<T>({
            ns,
            defaultUnitType: formModalProps.defaultValue?.unitType,
        });

    return useFormModal<T>({
        ...formModalProps,
        modalProps: {
            ...formModalProps.modalProps,
            style: {
                minWidth: '60vw',
                ...formModalProps.modalProps?.style,
            },
        },
        formProps: {
            layout: 'vertical',
            ...formModalProps.formProps,
            formItemsProps: equipmentTypeFormItems,
        },
    });
};
