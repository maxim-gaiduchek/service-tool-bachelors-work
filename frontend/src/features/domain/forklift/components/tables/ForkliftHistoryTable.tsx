import React from 'react';

import { Typography } from 'antd';
import { ForkliftDto } from 'features/domain/forklift';
import { HistoryTable } from 'features/domain/history';
import { useTranslation } from 'react-i18next';

import { StretchedFlex } from 'components/containers';

import {
    useForkliftChangeItemConfig,
    useForkliftHistoryActionConfig,
} from './helpers';

interface ForkliftHistoryTableProps {
    forklift: ForkliftDto;
}

export const ForkliftHistoryTable: React.FC<ForkliftHistoryTableProps> = ({
    forklift,
}) => {
    const { t } = useTranslation();
    const ns = 'forklift.page.detail.history.table';

    const forkliftActionConfigs = useForkliftHistoryActionConfig({ ns });
    const forkliftChangeItemConfigs = useForkliftChangeItemConfig();

    return (
        <StretchedFlex vertical byWidth>
            <Typography.Title level={3}>
                {t(`${ns}.header.title`)}
            </Typography.Title>
            <HistoryTable
                entityId={forklift.id}
                entityType="FORKLIFT"
                actionConfigs={forkliftActionConfigs}
                changeItemConfigs={forkliftChangeItemConfigs}
                ns={ns}
            />
        </StretchedFlex>
    );
};
