import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';

import {
    CreateServiceRequestTypeDto,
    useServiceRequestTypeCreateMutation,
} from 'features/domain/service-request-type';

import { useServiceRequestTypeFormModal } from './useServiceRequestTypeFormModal';

export const useServiceRequestTypeCreationModal = () => {
    const { notification } = App.useApp();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation('serviceRequestType', {
        keyPrefix: 'modal.create',
    });
    const { mutateAsync: createServiceRequestType, isPending: loading } =
        useServiceRequestTypeCreateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: CreateServiceRequestTypeDto) => {
        const resultDto = await createServiceRequestType(dto);
        notification.success({
            description: t('success', {
                name: fetchTranslationOrFallback(resultDto.names, lang),
            }),
        });
    };

    return useServiceRequestTypeFormModal<CreateServiceRequestTypeDto>({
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
