import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { FormProps, useFormModal } from 'components/forms';

import {
    CloseServiceRequestDto,
    ServiceRequestDto,
    useServiceRequestCloseFormItems,
    useServiceRequestCloseMutation,
} from 'features/domain/service-request';

interface UseServiceRequestCloseModalProps {
    serviceRequest: ServiceRequestDto;
}

export const useServiceRequestCloseModal = ({
    serviceRequest,
}: UseServiceRequestCloseModalProps) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('serviceRequest', {
        keyPrefix: 'modal.close',
    });

    const { mutateAsync: closeServiceRequest, isPending: loading } =
        useServiceRequestCloseMutation({
            errorTitle: () =>
                t('error', {
                    id: serviceRequest.id,
                }),
        });

    const onRequestClose = async (dto: CloseServiceRequestDto) => {
        await closeServiceRequest({
            id: serviceRequest.id,
            entity: dto,
        });
        notification.success({
            description: t('success', {
                id: serviceRequest.id,
            }),
        });
    };

    const formItems: FormProps<CloseServiceRequestDto>['formItemsProps'] =
        useServiceRequestCloseFormItems();

    return useFormModal<CloseServiceRequestDto>({
        modalProps: {
            title: t('title'),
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
