import { App } from 'antd';
import {
    CreateServiceRequestStatusDto,
    useServiceRequestStatusCreateMutation,
} from 'features/domain/service-request-status';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { useServiceRequestStatusFormModal } from './useServiceRequestStatusFormModal';

export const useServiceRequestStatusCreationModal = () => {
    const { notification } = App.useApp();
    const { mutateAsync: createServiceRequestStatus, isPending: loading } =
        useServiceRequestStatusCreateMutation();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'serviceRequestStatus.modal.create';

    const onFinish = async (dto: CreateServiceRequestStatusDto) => {
        try {
            const resultDto = await createServiceRequestStatus(dto);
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

    return useServiceRequestStatusFormModal<CreateServiceRequestStatusDto>({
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
