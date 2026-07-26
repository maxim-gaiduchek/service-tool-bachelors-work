import { App } from 'antd';
import { buildUserName } from 'features/domain/user';
import {
    UpdateWorkerDto,
    useWorkerUpdateMutation,
    WorkerDto,
} from 'features/domain/worker';
import { useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { useWorkerFormModal } from './useWorkerFormModal';

interface UseWorkerUpdateModalProps {
    worker: WorkerDto;
}

export const useWorkerUpdateModal = ({ worker }: UseWorkerUpdateModalProps) => {
    const { notification } = App.useApp();
    const { mutateAsync: updateWorker, isPending: loading } =
        useWorkerUpdateMutation();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'worker.modal.update';

    const onFinish = async (dto: UpdateWorkerDto) => {
        try {
            const resultDto = await updateWorker({
                id: worker.id,
                entity: dto,
            });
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

    return useWorkerFormModal<UpdateWorkerDto>({
        defaultValue: worker,
        updateCredentials: true,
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
