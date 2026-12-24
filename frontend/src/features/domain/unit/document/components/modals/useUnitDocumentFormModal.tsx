import {
    Form,
    FormProps,
    useFormModal,
    UseFormModalProps,
} from 'components/forms';

import { useUnitDocumentFormItems } from './useUnitDocumentFormItems';

export const useUnitDocumentFormModal = <T,>(
    formModalProps: UseFormModalProps<T>,
) => {
    const ns = 'unit:page.detail.document.modal.form';

    const [form] = Form.useForm<T>();

    const unitDocumentFormItems: FormProps<T>['formItemsProps'] =
        useUnitDocumentFormItems({
            ns,
            form,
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
            form,
            formItemsProps: unitDocumentFormItems,
        },
    });
};
