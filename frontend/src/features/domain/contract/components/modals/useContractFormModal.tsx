import { useContractFormItems } from 'features/domain/contract';

import { FormProps, useFormModal, UseFormModalProps } from 'components/forms';

export const useContractFormModal = <T,>(
    formModalProps: UseFormModalProps<T>,
) => {
    const ns = 'contract:modal.form';

    const contractFormItems: FormProps<T>['formItemsProps'] =
        useContractFormItems({
            ns,
        });

    return useFormModal<T>({
        ...formModalProps,
        formProps: {
            layout: 'vertical',
            ...formModalProps.formProps,
            formItemsProps: contractFormItems,
        },
    });
};
