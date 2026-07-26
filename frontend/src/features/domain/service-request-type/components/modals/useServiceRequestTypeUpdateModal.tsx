import { App } from 'antd';
import {
    ServiceRequestTypeDto,
    UpdateServiceRequestTypeDto,
    useServiceRequestTypeUpdateMutation,
} from 'features/domain/service-request-type';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { useServiceRequestTypeFormModal } from './useServiceRequestTypeFormModal';

interface UseServiceRequestTypeUpdateModalProps {
    serviceRequestType: ServiceRequestTypeDto;
}

export const useServiceRequestTypeUpdateModal = ({
    serviceRequestType,
}: UseServiceRequestTypeUpdateModalProps) => {
    const { notification } = App.useApp();
    const { mutateAsync: updateServiceRequestType, isPending: loading } =
        useServiceRequestTypeUpdateMutation();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'serviceRequestType.modal.update';

    const onFinish = async (dto: UpdateServiceRequestTypeDto) => {
        try {
            const resultDto = await updateServiceRequestType({
                id: serviceRequestType.id,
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

    return useServiceRequestTypeFormModal<UpdateServiceRequestTypeDto>({
        defaultValue: serviceRequestType,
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
