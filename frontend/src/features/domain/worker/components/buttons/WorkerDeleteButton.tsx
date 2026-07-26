import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { PATHS } from 'app/router';
import { buildUserName } from 'features/domain/user';
import { useWorkerDeleteMutation, WorkerDto } from 'features/domain/worker';
import { useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';

import { ConfirmationButton } from 'components/buttons';

interface WorkerDeleteButtonProps {
    worker: WorkerDto;
}

export const WorkerDeleteButton: React.FC<
    WorkerDeleteButtonProps & PropsWithChildren
> = ({ worker, children }) => {
    const { mutateAsync: deleteWorker } = useWorkerDeleteMutation();
    const { notification } = App.useApp();
    const navigate = useNavigate();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'worker.page.actions.delete';

    const onDelete = async () =>
        deleteWorker({ id: worker.id })
            .then(() => {
                notification.success({
                    description: t(`${ns}.success`, {
                        fullName: buildUserName(worker, lang),
                    }),
                });
            })
            .then(() => {
                navigate(PATHS.SERVICE.WORKERS.ROOT);
            })
            .catch(() => {
                notification.error({
                    description: t(`${ns}.error`, {
                        fullName: buildUserName(worker, lang),
                    }),
                });
            });
    return (
        <ConfirmationButton
            icon={<DeleteOutlined />}
            danger
            title={t(`${ns}.confirmTitle`, {
                fullName: buildUserName(worker, lang),
            })}
            description={t(`${ns}.confirmDescription`)}
            onConfirm={onDelete}
        >
            {children}
        </ConfirmationButton>
    );
};
