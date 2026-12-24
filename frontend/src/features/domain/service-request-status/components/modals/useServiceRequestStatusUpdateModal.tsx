import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';

import {
    ServiceRequestStatusDto,
    UpdateServiceRequestStatusDto,
    useServiceRequestStatusUpdateMutation,
} from 'features/domain/service-request-status';

import { useServiceRequestStatusFormModal } from './useServiceRequestStatusFormModal';

interface UseServiceRequestStatusUpdateModalProps {
    serviceRequestStatus: ServiceRequestStatusDto;
}

export const useServiceRequestStatusUpdateModal = ({
    serviceRequestStatus,
}: UseServiceRequestStatusUpdateModalProps) => {
    const { notification } = App.useApp();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation('serviceRequestStatus', {
        keyPrefix: 'modal.update',
    });
    const { mutateAsync: updateServiceRequestStatus, isPending: loading } =
        useServiceRequestStatusUpdateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: UpdateServiceRequestStatusDto) => {
        const resultDto = await updateServiceRequestStatus({
            id: serviceRequestStatus.id,
            entity: dto,
        });
        notification.success({
            description: t('success', {
                name: fetchTranslationOrFallback(resultDto.names, lang),
            }),
        });
    };

    return useServiceRequestStatusFormModal<UpdateServiceRequestStatusDto>({
        defaultValue: serviceRequestStatus,
        modalProps: {
            title: t('title'),
            confirmLoading: loading,
        },
        formProps: {
            onFinish,
            disabled: loading,
        },
    });
};
