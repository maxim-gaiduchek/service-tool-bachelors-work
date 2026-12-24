import { App } from 'antd';
import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';

import { useLanguageConfig } from 'features/lang';

import { buildUserName, useUserDeleteModal } from 'features/domain/user';
import { useWorkerDeleteMutation, WorkerDto } from 'features/domain/worker';

interface UseWorkerDeleteModalProps {
    worker: WorkerDto;
}

export const useWorkerDeleteModal = ({ worker }: UseWorkerDeleteModalProps) => {
    const { notification } = App.useApp();
    const navigate = useNavigate();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation('worker', { keyPrefix: 'action.delete' });
    const fullName = buildUserName(worker, lang);

    const { mutateAsync: deleteWorker } = useWorkerDeleteMutation({
        errorTitle: () => t('error', { fullName }),
    });

    const onDelete = async () => {
        await deleteWorker({ id: worker.id });
        notification.success({ description: t('success', { fullName }) });
        navigate(PATHS.SERVICE.WORKERS.ROOT, { replace: true });
    };

    return useUserDeleteModal({
        user: worker,
        title: t('confirmTitle', { fullName }),
        description: t('confirmDescription'),
        onDelete,
    });
};
