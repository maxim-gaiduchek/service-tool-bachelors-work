import { useForkliftFormItems } from 'features/domain/forklift';
import { useLanguageConfig } from 'features/lang';

import { FormProps, useFormModal, UseFormModalProps } from 'components/forms';

export const useForkliftFormModal = <T,>(
    formModalProps: UseFormModalProps<T>,
) => {
    const { antdPickerLocale } = useLanguageConfig();
    const ns = 'forklift.modal.form';

    const formItems: FormProps<T>['formItemsProps'] = useForkliftFormItems({
        ns,
        antdPickerLocale,
    });

    return useFormModal<T>({
        ...formModalProps,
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
