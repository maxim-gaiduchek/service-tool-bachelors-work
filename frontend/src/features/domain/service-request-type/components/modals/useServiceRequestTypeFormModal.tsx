import { useServiceRequestTypeFormItems } from 'features/domain/service-request-type';

import { FormProps, useFormModal, UseFormModalProps } from 'components/forms';

export const useServiceRequestTypeFormModal = <T,>(
    formModalProps: UseFormModalProps<T>,
) => {
    const ns = 'serviceRequestType.modal.form';

    const serviceRequestTypeFormItems: FormProps<T>['formItemsProps'] =
        useServiceRequestTypeFormItems<T>({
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
            formItemsProps: serviceRequestTypeFormItems,
        },
    });
};
