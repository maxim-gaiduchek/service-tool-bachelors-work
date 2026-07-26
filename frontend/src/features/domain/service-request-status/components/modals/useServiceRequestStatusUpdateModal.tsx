import { App } from 'antd';
import {
    ServiceRequestStatusDto,
    UpdateServiceRequestStatusDto,
    useServiceRequestStatusUpdateMutation,
} from 'features/domain/service-request-status';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { useServiceRequestStatusFormModal } from './useServiceRequestStatusFormModal';

interface UseServiceRequestStatusUpdateModalProps {
    serviceRequestStatus: ServiceRequestStatusDto;
}

export const useServiceRequestStatusUpdateModal = ({
    serviceRequestStatus,
}: UseServiceRequestStatusUpdateModalProps) => {
    const { notification } = App.useApp();
    const { mutateAsync: updateServiceRequestStatus, isPending: loading } =
        useServiceRequestStatusUpdateMutation();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'serviceRequestStatus.modal.update';

    const onFinish = async (dto: UpdateServiceRequestStatusDto) => {
        try {
            const resultDto = await updateServiceRequestStatus({
                id: serviceRequestStatus.id,
                entity: dto,
            });
            notification.success({
                description: t(`${ns}.success`, {
                    name: fetchTranslationOrFallback(resultDto.names, lang),
                }),
            });
        } catch (e) {
            notification.error({
                description: t(`${ns}.error`),
            });
            throw e;
        }
    };

    return useServiceRequestStatusFormModal<UpdateServiceRequestStatusDto>({
        defaultValue: serviceRequestStatus,
        modalProps: {
            title: t(`${ns}.title`),
            confirmLoading: loading,
        },
        formProps: {
            onFinish,
            disabled: loading,
        },
    });
};
