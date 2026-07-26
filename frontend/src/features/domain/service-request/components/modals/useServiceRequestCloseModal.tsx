import { App } from 'antd';
import {
    CloseServiceRequestDto,
    ServiceRequestDto,
    useServiceRequestCloseFormItems,
    useServiceRequestCloseMutation,
} from 'features/domain/service-request';
import { useTranslation } from 'react-i18next';

import { FormProps, useFormModal } from 'components/forms';

interface UseServiceRequestCloseModalProps {
    serviceRequest: ServiceRequestDto;
}

export const useServiceRequestCloseModal = ({
    serviceRequest,
}: UseServiceRequestCloseModalProps) => {
    const { notification } = App.useApp();

    const { t } = useTranslation();
    const ns = 'serviceRequest.modal.close';

    const { mutateAsync: closeServiceRequest, isPending: loading } =
        useServiceRequestCloseMutation();

    const onRequestClose = async (dto: CloseServiceRequestDto) => {
        try {
            await closeServiceRequest({
                id: serviceRequest.id,
                entity: dto,
            });
            notification.success({
                description: t(`${ns}.success`, {
                    id: serviceRequest.id,
                }),
            });
        } catch (e) {
            notification.error({
                description: t(`${ns}.error`, {
                    id: serviceRequest.id,
                }),
            });
            throw e;
        }
    };

    const formItems: FormProps<CloseServiceRequestDto>['formItemsProps'] =
        useServiceRequestCloseFormItems();

    return useFormModal<CloseServiceRequestDto>({
        modalProps: {
            title: t(`${ns}.title`),
            confirmLoading: loading,
        },
        formProps: {
            layout: 'vertical',
            onFinish: onRequestClose,
            formItemsProps: formItems,
            disabled: loading,
        },
    });
};
