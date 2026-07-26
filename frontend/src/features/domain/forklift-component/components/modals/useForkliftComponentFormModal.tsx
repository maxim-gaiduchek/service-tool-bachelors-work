import { useForkliftComponentFormItems } from 'features/domain/forklift-component';
import { useLanguageConfig } from 'features/lang';

import { FormProps, useFormModal, UseFormModalProps } from 'components/forms';

export const useForkliftComponentFormModal = <T,>(
    formModalProps: UseFormModalProps<T>,
) => {
    const { antdPickerLocale } = useLanguageConfig();
    const ns = 'forkliftComponent.modal.form';

    const workerFormItems: FormProps<T>['formItemsProps'] =
        useForkliftComponentFormItems({
            ns,
            antdPickerLocale,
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
            formItemsProps: workerFormItems,
        },
    });
};
