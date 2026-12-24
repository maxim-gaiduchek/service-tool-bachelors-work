import React from 'react';

import { useTranslation } from 'react-i18next';

import { DeletedStatus } from 'components/text';

import { isBoolean } from 'features/common';

import { useCustomFieldsHistoryActionConfig } from 'features/domain/custom-field';
import {
    HistoryChangeItemConfig,
    HistorySection,
    HistoryTable,
    HistoryTableActionConfig,
} from 'features/domain/history';
import { RegionDto } from 'features/domain/region';
import { WORKER_ROLES } from 'features/domain/user';

interface RegionHistoryTableProps {
    region: RegionDto;
}

export const RegionHistoryTable: React.FC<RegionHistoryTableProps> = ({
    region,
}) => {
    const { t } = useTranslation();
    const ns = 'region:page.detail.history.table';
    const customFieldsActionConfig = useCustomFieldsHistoryActionConfig();

    const actionConfigs: HistoryTableActionConfig[] = [
        { action: 'CREATE_REGION' },
        { action: 'UPDATE_REGION' },
        { action: 'DELETE_REGION' },
        customFieldsActionConfig,
    ];
    const changeItemConfigs: HistoryChangeItemConfig<RegionDto>[] = [
        {
            fieldName: 'deleted',
            renderValue: (value, old) =>
                isBoolean(value) ? (
                    <DeletedStatus
                        deleted={value}
                        type={old ? 'secondary' : undefined}
                    />
                ) : (
                    '-'
                ),
        },
    ];

    return (
        <HistorySection title={t(`${ns}.header.title`)} roles={WORKER_ROLES}>
            <HistoryTable
                entityId={region.id}
                entityType="REGION"
                actionConfigs={actionConfigs}
                changeItemConfigs={changeItemConfigs}
                ns={ns}
            />
        </HistorySection>
    );
};
