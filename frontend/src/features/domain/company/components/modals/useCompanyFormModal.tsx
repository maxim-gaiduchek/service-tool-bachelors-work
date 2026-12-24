import { FormProps } from 'components/forms';

import { useCompanyFormItems } from 'features/domain/company';
import {
    CustomFieldsFormModalProps,
    useCustomFieldsFormModal,
} from 'features/domain/custom-field';

export const useCompanyFormModal = <T,>(
    formModalProps: CustomFieldsFormModalProps<T>,
) => {
    const ns = 'company:modal.form';

    const companyFormItems: FormProps<T>['formItemsProps'] =
        useCompanyFormItems({
            ns,
        });

    return useCustomFieldsFormModal<T>({
        ...formModalProps,
        entityType: 'COMPANY',
        formProps: {
            layout: 'vertical',
            ...formModalProps.formProps,
            formItemsProps: companyFormItems,
        },
    });
};
