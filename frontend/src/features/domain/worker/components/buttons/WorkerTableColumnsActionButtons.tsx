import React from 'react';

import { EditOutlined } from '@ant-design/icons';

import { GuardedButton } from 'components/buttons';
import { TableActions } from 'components/tables';

import { getWorkerManagementRoles } from 'features/domain/user';
import { useWorkerUpdateModal, WorkerDto } from 'features/domain/worker';

interface WorkerTableColumnsActionButtonsProps {
    worker: WorkerDto;
}

export const WorkerTableColumnsActionButtons: React.FC<
    WorkerTableColumnsActionButtonsProps
> = ({ worker }) => {
    const { modal: workerUpdateModal, show: showWorkerUpdateModal } =
        useWorkerUpdateModal({ worker });

    return (
        <TableActions>
            <GuardedButton
                hint="edit"
                roles={getWorkerManagementRoles(worker.roles)}
                icon={<EditOutlined />}
                onClick={showWorkerUpdateModal}
                disabled={worker.deleted}
            />
            {workerUpdateModal}
        </TableActions>
    );
};
