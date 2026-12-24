import React from 'react';

import { DeleteOutlined, EditOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

import { useUser } from 'features/auth';
import { useLanguageConfig } from 'features/lang';

import { buildUserName, getWorkerManagementRoles } from 'features/domain/user';
import {
    useWorkerDeleteModal,
    useWorkerUpdateModal,
    WorkerDto,
} from 'features/domain/worker';

interface WorkerPageHeaderProps {
    worker: WorkerDto;
}

export const WorkerPageHeader: React.FC<WorkerPageHeaderProps> = ({
    worker,
}) => {
    const { user } = useUser();
    const { lang } = useLanguageConfig();
    const { t } = useTranslation('worker', { keyPrefix: 'page.detail.header' });

    const { modal: workerUpdateModal, show: showWorkerUpdateModal } =
        useWorkerUpdateModal({ worker });
    const { modal: workerDeleteModal, show: showWorkerDeleteModal } =
        useWorkerDeleteModal({ worker });

    const self = user?.id === worker.id;
    const managementRoles = getWorkerManagementRoles(worker.roles);

    return (
        <>
            <PageHeader
                title={buildUserName(worker, lang)}
                path
                pathTitle={buildUserName(worker, lang)}
                extra={
                    <>
                        <GuardedButton
                            roles={managementRoles}
                            icon={<EditOutlined />}
                            onClick={showWorkerUpdateModal}
                            disabled={worker.deleted}
                        >
                            {t('editButton')}
                        </GuardedButton>
                        {!self && (
                            <GuardedButton
                                roles={managementRoles}
                                icon={<DeleteOutlined />}
                                danger
                                onClick={showWorkerDeleteModal}
                                disabled={worker.deleted}
                            >
                                {t('deleteButton')}
                            </GuardedButton>
                        )}
                    </>
                }
            />
            {workerUpdateModal}
            {workerDeleteModal}
        </>
    );
};
