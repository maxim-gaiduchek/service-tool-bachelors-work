import React from 'react';

import { Typography } from 'antd';
import { ContractDto } from 'features/domain/contract';
import { HistoryTable } from 'features/domain/history';
import { useTranslation } from 'react-i18next';

import { StretchedFlex } from 'components/containers';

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
        <StretchedFlex vertical byWidth>
            <Typography.Title level={3}>{t('header.title')}</Typography.Title>
            <HistoryTable
                entityId={contract.id}
                entityType="CONTRACT"
                actionConfigs={contractActionConfigs}
                changeItemConfigs={contractChangeItemConfigs}
                ns={ns}
            />
        </StretchedFlex>
    );
};
