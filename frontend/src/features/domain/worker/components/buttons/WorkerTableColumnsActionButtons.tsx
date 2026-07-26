import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { useWorkerUpdateModal, WorkerDto } from 'features/domain/worker';

import { GuardedButton } from 'components/buttons';

interface WorkerTableColumnsActionButtonsProps {
    worker: WorkerDto;
}

export const WorkerTableColumnsActionButtons: React.FC<
    WorkerTableColumnsActionButtonsProps
> = ({ worker }) => {
    const { modal: workerUpdateModal, show: showWorkerUpdateModal } =
        useWorkerUpdateModal({ worker });

    return (
        <Space style={{ margin: 10 }}>
            <GuardedButton
                roles={['ROLE_ADMIN']}
                icon={<EditOutlined />}
                onClick={showWorkerUpdateModal}
            />
            {workerUpdateModal}
        </Space>
    );
};
