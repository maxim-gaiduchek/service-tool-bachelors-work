import { useWorkerFormItems } from 'features/domain/worker';

import {
    Form,
    FormProps,
    useFormModal,
    UseFormModalProps,
} from 'components/forms';

interface UseWorkerFormModalProps<T> extends UseFormModalProps<T> {
    createCredentials?: boolean;
    updateCredentials?: boolean;
}

export const useWorkerFormModal = <T,>({
    createCredentials,
    updateCredentials,
    ...formModalProps
}: UseWorkerFormModalProps<T>) => {
    const ns = 'worker.modal.form';

    const [form] = Form.useForm<T>();

    const workerFormItems: FormProps<T>['formItemsProps'] = useWorkerFormItems({
        form,
        ns,
        createCredentials,
        updateCredentials,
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
            form,
            formItemsProps: workerFormItems,
        },
    });
};
