import { FormProps } from 'components/forms';

import { useLanguageConfig } from 'features/lang';

import { useAttachmentFormItems } from 'features/domain/attachment';
import {
    CustomFieldsFormModalProps,
    useCustomFieldsFormModal,
} from 'features/domain/custom-field';

export const useAttachmentFormModal = <T,>(
    formModalProps: CustomFieldsFormModalProps<T>,
) => {
    const { antdPickerLocale } = useLanguageConfig();
    const ns = 'attachment:modal.form';

    const workerFormItems: FormProps<T>['formItemsProps'] =
        useAttachmentFormItems({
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
            formItemsProps: workerFormItems,
        },
    });
};
