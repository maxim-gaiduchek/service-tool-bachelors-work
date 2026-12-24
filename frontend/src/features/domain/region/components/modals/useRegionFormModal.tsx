import { FormProps } from 'components/forms';

import {
    CustomFieldsFormModalProps,
    useCustomFieldsFormModal,
} from 'features/domain/custom-field';
import { useRegionFormItems } from 'features/domain/region';

export const useRegionFormModal = <T,>(
    formModalProps: CustomFieldsFormModalProps<T>,
) => {
    const ns = 'region:modal.form';

    const regionFormItems: FormProps<T>['formItemsProps'] =
        useRegionFormItems<T>({ ns });

    return useCustomFieldsFormModal<T>({
        ...formModalProps,
        entityType: 'REGION',
        formProps: {
            layout: 'vertical',
            ...formModalProps.formProps,
            formItemsProps: regionFormItems,
        },
    });
};
