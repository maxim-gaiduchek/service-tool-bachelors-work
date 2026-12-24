import { FormProps } from 'components/forms';

import { useLanguageConfig } from 'features/lang';

import {
    CustomFieldsFormModalProps,
    useCustomFieldsFormModal,
} from 'features/domain/custom-field';
import { useTruckFormItems } from 'features/domain/truck';

export const useTruckFormModal = <T,>(
    formModalProps: CustomFieldsFormModalProps<T>,
) => {
    const { antdPickerLocale } = useLanguageConfig();
    const ns = 'truck:modal.form';

    const formItems: FormProps<T>['formItemsProps'] = useTruckFormItems({
        ns,
        antdPickerLocale,
    });

    return useCustomFieldsFormModal<T>({
        ...formModalProps,
        entityType: 'UNIT',
        modalProps: {
            ...formModalProps.modalProps,
            style: {
                minWidth: '80vw',
                ...formModalProps.modalProps?.style,
            },
        },
        formProps: {
            layout: 'vertical',
            ...formModalProps.formProps,
            formItemsProps: formItems,
        },
    });
};
