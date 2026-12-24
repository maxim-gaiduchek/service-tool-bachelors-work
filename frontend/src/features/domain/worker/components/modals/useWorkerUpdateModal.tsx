import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { useLanguageConfig } from 'features/lang';

import { buildUserName } from 'features/domain/user';
import {
    UpdateWorkerDto,
    useWorkerUpdateMutation,
    WorkerDto,
} from 'features/domain/worker';

import { useWorkerFormModal } from './useWorkerFormModal';

interface UseWorkerUpdateModalProps {
    worker: WorkerDto;
}

export const useWorkerUpdateModal = ({ worker }: UseWorkerUpdateModalProps) => {
    const { notification } = App.useApp();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation('worker', { keyPrefix: 'modal.update' });
    const { mutateAsync: updateWorker, isPending: loading } =
        useWorkerUpdateMutation({ errorTitle: () => t('error') });

    const onFinish = async (dto: UpdateWorkerDto) => {
        const resultDto = await updateWorker({
            id: worker.id,
            entity: dto,
        });
        notification.success({
            description: t('success', {
                fullName: buildUserName(resultDto, lang),
            }),
        });
    };

    return useWorkerFormModal<UpdateWorkerDto>({
        entityId: worker.id,
        defaultValue: worker,
        credentialsActionType: 'update',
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
