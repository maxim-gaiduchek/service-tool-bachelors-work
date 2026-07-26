import { useCompanyFormItems } from 'features/domain/company';

import { FormProps, useFormModal, UseFormModalProps } from 'components/forms';

export const useCompanyFormModal = <T,>(
    formModalProps: UseFormModalProps<T>,
) => {
    const ns = 'company.modal.form';

    const companyFormItems: FormProps<T>['formItemsProps'] =
        useCompanyFormItems({
            ns,
        });

    return useFormModal<T>({
        ...formModalProps,
        formProps: {
            layout: 'vertical',
            ...formModalProps.formProps,
            formItemsProps: companyFormItems,
        },
    });
};
