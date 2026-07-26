import {
    ServiceRequestStatusExpectedDto,
    useServiceRequestStatusFormItems,
} from 'features/domain/service-request-status';

import {
    Form,
    FormProps,
    useFormModal,
    UseFormModalProps,
} from 'components/forms';

export const useServiceRequestStatusFormModal = <
    T extends ServiceRequestStatusExpectedDto,
>(
    formModalProps: UseFormModalProps<T>,
) => {
    const ns = 'serviceRequestStatus.modal.form';

    const [form] = Form.useForm<T>();

    const serviceRequestStatusFormItems: FormProps<T>['formItemsProps'] =
        useServiceRequestStatusFormItems<T>({
            form,
            ns,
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
            formItemsProps: serviceRequestStatusFormItems,
        },
    });
};
