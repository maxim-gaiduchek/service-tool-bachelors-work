import React from 'react';

import { useTranslation } from 'react-i18next';

import { DeletedStatus } from 'components/text';

import { isBoolean } from 'features/common';

import { CompanyLink } from 'features/domain/company';
import { useCustomFieldsHistoryActionConfig } from 'features/domain/custom-field';
import {
    HistoryChangeItemConfig,
    HistorySection,
    HistoryTable,
    HistoryTableActionConfig,
    isHistoryNamedEntity,
} from 'features/domain/history';
import { LocationDto } from 'features/domain/location';
import { RegionLink } from 'features/domain/region';
import { WORKER_ROLES } from 'features/domain/user';

interface LocationHistoryTableProps {
    location: LocationDto;
}

export const LocationHistoryTable: React.FC<LocationHistoryTableProps> = ({
    location,
}) => {
    const { t } = useTranslation();
    const ns = 'location:page.detail.history.table';
    const customFieldsActionConfig = useCustomFieldsHistoryActionConfig();

    const actionConfigs: HistoryTableActionConfig[] = [
        { action: 'CREATE_LOCATION' },
        { action: 'UPDATE_LOCATION' },
        { action: 'DELETE_LOCATION' },
        customFieldsActionConfig,
    ];
    const changeItemConfigs: HistoryChangeItemConfig<LocationDto>[] = [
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
        {
            fieldName: 'region',
            renderValue: (value) =>
                isHistoryNamedEntity(value) ? (
                    <RegionLink region={value} />
                ) : (
                    '-'
                ),
        },
        {
            fieldName: 'company',
            renderValue: (value, old) =>
                isHistoryNamedEntity(value) ? (
                    <CompanyLink
                        company={value}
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
                entityId={location.id}
                entityType="LOCATION"
                actionConfigs={actionConfigs}
                changeItemConfigs={changeItemConfigs}
                ns={ns}
            />
        </HistorySection>
    );
};
