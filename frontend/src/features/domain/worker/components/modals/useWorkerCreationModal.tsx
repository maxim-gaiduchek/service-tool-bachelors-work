import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { useLanguageConfig } from 'features/lang';

import { buildUserName } from 'features/domain/user';
import {
    CreateWorkerDto,
    useWorkerCreateMutation,
} from 'features/domain/worker';

import { useWorkerFormModal } from './useWorkerFormModal';

export const useWorkerCreationModal = () => {
    const { notification } = App.useApp();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation('worker', { keyPrefix: 'modal.create' });
    const { mutateAsync: createWorker, isPending: loading } =
        useWorkerCreateMutation({ errorTitle: () => t('error') });

    const onFinish = async ({
        credentials,
        ...createWorkerDto
    }: CreateWorkerDto) => {
        const dto = {
            ...createWorkerDto,
            credentials:
                credentials && credentials.registrationType !== 'NONE'
                    ? {
                          ...credentials,
                          email: createWorkerDto.email,
                      }
                    : undefined,
        };
        const resultDto = await createWorker(dto);
        notification.success({
            description: t('success', {
                fullName: buildUserName(resultDto, lang),
            }),
        });
    };

    return useWorkerFormModal<CreateWorkerDto>({
        credentialsActionType: 'create',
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
