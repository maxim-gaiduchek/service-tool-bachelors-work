import { useRegionFormItems } from 'features/domain/region';

import { FormProps, useFormModal, UseFormModalProps } from 'components/forms';

export const useRegionFormModal = <T,>(
    formModalProps: UseFormModalProps<T>,
) => {
    const ns = 'region.modal.form';

    const regionFormItems: FormProps<T>['formItemsProps'] =
        useRegionFormItems<T>({ ns });

    return useFormModal<T>({
        ...formModalProps,
        formProps: {
            layout: 'vertical',
            ...formModalProps.formProps,
            formItemsProps: regionFormItems,
        },
    });
};
