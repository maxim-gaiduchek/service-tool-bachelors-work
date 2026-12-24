import { FormProps } from 'components/forms';

import { useContractFormItems } from 'features/domain/contract';
import {
    CustomFieldsFormModalProps,
    useCustomFieldsFormModal,
} from 'features/domain/custom-field';

export const useContractFormModal = <T,>(
    formModalProps: CustomFieldsFormModalProps<T>,
) => {
    const ns = 'contract:modal.form';

    const contractFormItems: FormProps<T>['formItemsProps'] =
        useContractFormItems({
            ns,
        });

    return useCustomFieldsFormModal<T>({
        ...formModalProps,
        entityType: 'CONTRACT',
        formProps: {
            layout: 'vertical',
            ...formModalProps.formProps,
            formItemsProps: contractFormItems,
        },
    });
};
