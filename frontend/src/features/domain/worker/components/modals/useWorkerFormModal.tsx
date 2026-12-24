import { Form, FormProps } from 'components/forms';

import {
    CustomFieldsFormModalProps,
    useCustomFieldsFormModal,
} from 'features/domain/custom-field';
import { UserDtoWithCredentials } from 'features/domain/user';
import {
    useWorkerFormItems,
    UseWorkerFormItemsProps,
} from 'features/domain/worker';

export interface UseWorkerFormModalProps<
    T,
> extends CustomFieldsFormModalProps<T> {
    credentialsActionType: UseWorkerFormItemsProps<T>['credentialsActionType'];
}

export const useWorkerFormModal = <T extends UserDtoWithCredentials>({
    credentialsActionType,
    ...formModalProps
}: UseWorkerFormModalProps<T>) => {
    const ns = 'worker:modal.form';

    const [form] = Form.useForm<T>();

    const workerFormItems: FormProps<T>['formItemsProps'] = useWorkerFormItems({
        form,
        ns,
        credentialsActionType,
    });

    return useCustomFieldsFormModal<T>({
        ...formModalProps,
        entityType: 'USER',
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
