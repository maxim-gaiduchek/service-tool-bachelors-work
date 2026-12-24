import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';

import {
    CreateServiceRequestStatusDto,
    useServiceRequestStatusCreateMutation,
} from 'features/domain/service-request-status';

import { useServiceRequestStatusFormModal } from './useServiceRequestStatusFormModal';

export const useServiceRequestStatusCreationModal = () => {
    const { notification } = App.useApp();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation('serviceRequestStatus', {
        keyPrefix: 'modal.create',
    });
    const { mutateAsync: createServiceRequestStatus, isPending: loading } =
        useServiceRequestStatusCreateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: CreateServiceRequestStatusDto) => {
        const resultDto = await createServiceRequestStatus(dto);
        notification.success({
            description: t('success', {
                name: fetchTranslationOrFallback(resultDto.names, lang),
            }),
        });
    };

    return useServiceRequestStatusFormModal<CreateServiceRequestStatusDto>({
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
