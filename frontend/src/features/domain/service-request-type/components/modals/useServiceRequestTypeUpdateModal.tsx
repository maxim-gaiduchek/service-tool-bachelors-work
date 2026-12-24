import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';

import {
    ServiceRequestTypeDto,
    UpdateServiceRequestTypeDto,
    useServiceRequestTypeUpdateMutation,
} from 'features/domain/service-request-type';

import { useServiceRequestTypeFormModal } from './useServiceRequestTypeFormModal';

interface UseServiceRequestTypeUpdateModalProps {
    serviceRequestType: ServiceRequestTypeDto;
}

export const useServiceRequestTypeUpdateModal = ({
    serviceRequestType,
}: UseServiceRequestTypeUpdateModalProps) => {
    const { notification } = App.useApp();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation('serviceRequestType', {
        keyPrefix: 'modal.update',
    });
    const { mutateAsync: updateServiceRequestType, isPending: loading } =
        useServiceRequestTypeUpdateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: UpdateServiceRequestTypeDto) => {
        const resultDto = await updateServiceRequestType({
            id: serviceRequestType.id,
            entity: dto,
        });
        notification.success({
            description: t('success', {
                name: fetchTranslationOrFallback(resultDto.names, lang),
            }),
        });
    };

    return useServiceRequestTypeFormModal<UpdateServiceRequestTypeDto>({
        defaultValue: serviceRequestType,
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
