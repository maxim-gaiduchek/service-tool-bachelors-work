import { App } from 'antd';
import { buildUserName } from 'features/domain/user';
import {
    CreateWorkerDto,
    useWorkerCreateMutation,
} from 'features/domain/worker';
import { useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { useWorkerFormModal } from './useWorkerFormModal';

export const useWorkerCreationModal = () => {
    const { notification } = App.useApp();
    const { mutateAsync: createWorker, isPending: loading } =
        useWorkerCreateMutation();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'worker.modal.create';

    const onFinish = async (dto: CreateWorkerDto) => {
        try {
            const resultDto = await createWorker(dto);
            notification.success({
                description: t(`${ns}.success`, {
                    fullName: buildUserName(resultDto, lang),
                }),
            });
        } catch (e) {
            notification.error({
                description: t(`${ns}.error`),
            });
            throw e;
        }
    };

    return useWorkerFormModal<CreateWorkerDto>({
        createCredentials: true,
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
