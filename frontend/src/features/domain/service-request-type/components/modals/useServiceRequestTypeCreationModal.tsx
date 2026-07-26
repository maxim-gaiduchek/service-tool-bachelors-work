import { App } from 'antd';
import {
    CreateServiceRequestTypeDto,
    useServiceRequestTypeCreateMutation,
} from 'features/domain/service-request-type';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { useServiceRequestTypeFormModal } from './useServiceRequestTypeFormModal';

export const useServiceRequestTypeCreationModal = () => {
    const { notification } = App.useApp();
    const { mutateAsync: createServiceRequestType, isPending: loading } =
        useServiceRequestTypeCreateMutation();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'serviceRequestType.modal.create';

    const onFinish = async (dto: CreateServiceRequestTypeDto) => {
        try {
            const resultDto = await createServiceRequestType(dto);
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

    return useServiceRequestTypeFormModal<CreateServiceRequestTypeDto>({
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
