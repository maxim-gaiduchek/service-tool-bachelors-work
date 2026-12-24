import React from 'react';

import { useTranslation } from 'react-i18next';

import {
    HistorySection,
    HistoryTable,
    UserActionsHistoryTable,
} from 'features/domain/history';
import { USER_MANAGEMENT_ROLES } from 'features/domain/user';
import { WorkerDto } from 'features/domain/worker';

import {
    useWorkerChangeItemConfig,
    useWorkerHistoryActionConfig,
} from './helpers';

interface WorkerHistoryTableProps {
    worker: WorkerDto;
}

export const WorkerHistoryTable: React.FC<WorkerHistoryTableProps> = ({
    worker,
}) => {
    const { t } = useTranslation();
    const ns = 'worker:page.detail.history.table';

    const workerActionConfigs = useWorkerHistoryActionConfig();
    const workerChangeItemConfigs = useWorkerChangeItemConfig();

    return (
        <>
            <HistorySection
                title={t(`${ns}.header.title`)}
                roles={USER_MANAGEMENT_ROLES}
            >
                <HistoryTable
                    entityId={worker.id}
                    entityType="WORKER"
                    actionConfigs={workerActionConfigs}
                    changeItemConfigs={workerChangeItemConfigs}
                    ns={ns}
                />
            </HistorySection>
            <HistorySection
                title={t('history:userActions.title')}
                roles={USER_MANAGEMENT_ROLES}
            >
                <UserActionsHistoryTable userId={worker.id} />
            </HistorySection>
        </>
    );
};
