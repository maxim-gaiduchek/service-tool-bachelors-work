import React from 'react';

import { useTranslation } from 'react-i18next';

import { ContractDto } from 'features/domain/contract';
import { HistorySection, HistoryTable } from 'features/domain/history';
import { WORKER_ROLES } from 'features/domain/user';

import {
    useContractChangeItemConfig,
    useContractHistoryActionConfig,
} from './helpers';

interface ContractHistoryTableProps {
    contract: ContractDto;
}

export const ContractHistoryTable: React.FC<ContractHistoryTableProps> = ({
    contract,
}) => {
    const { t } = useTranslation('contract', {
        keyPrefix: 'page.detail.history.table',
    });
    const ns = 'contract:page.detail.history.table';

    const contractActionConfigs = useContractHistoryActionConfig();
    const contractChangeItemConfigs = useContractChangeItemConfig();

    return (
        <HistorySection title={t('header.title')} roles={WORKER_ROLES}>
            <HistoryTable
                entityId={contract.id}
                entityType="CONTRACT"
                actionConfigs={contractActionConfigs}
                changeItemConfigs={contractChangeItemConfigs}
                ns={ns}
            />
        </HistorySection>
    );
};
