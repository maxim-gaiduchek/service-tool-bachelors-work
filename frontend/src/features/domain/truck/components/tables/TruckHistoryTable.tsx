import React from 'react';

import { useTranslation } from 'react-i18next';

import { HistorySection, HistoryTable } from 'features/domain/history';
import { TruckDto } from 'features/domain/truck';
import { WORKER_ROLES } from 'features/domain/user';

import {
    useTruckChangeItemConfig,
    useTruckHistoryActionConfig,
} from './helpers';

interface TruckHistoryTableProps {
    truck: TruckDto;
}

export const TruckHistoryTable: React.FC<TruckHistoryTableProps> = ({
    truck,
}) => {
    const { t } = useTranslation();
    const ns = 'truck:page.detail.history.table';

    const truckActionConfigs = useTruckHistoryActionConfig({ ns });
    const truckChangeItemConfigs = useTruckChangeItemConfig();

    return (
        <HistorySection title={t(`${ns}.header.title`)} roles={WORKER_ROLES}>
            <HistoryTable
                entityId={truck.id}
                entityType="TRUCK"
                actionConfigs={truckActionConfigs}
                changeItemConfigs={truckChangeItemConfigs}
                ns={ns}
            />
        </HistorySection>
    );
};
