import React from 'react';

import { useTranslation } from 'react-i18next';

import { CollapsedList } from 'components/containers';
import { DeletedStatus } from 'components/text';

import { isBoolean } from 'features/common';

import {
    HistoryTableProps,
    toHistoryNamedEntities,
    toHistoryStrings,
} from 'features/domain/history';
import { RegionLink } from 'features/domain/region';
import { Role, RoleBadge, ROLES } from 'features/domain/user';

interface WorkerHistoryValues {
    sex: string;
    authEnabled: boolean;
    deleted: boolean;
    roles: Role[];
    regions: unknown[];
}

const isRole = (value: string): value is Role =>
    (ROLES as readonly string[]).includes(value);

export const useWorkerChangeItemConfig =
    (): HistoryTableProps<WorkerHistoryValues>['changeItemConfigs'] => {
        const { t: tUser } = useTranslation('user');
        const { t: tHistory } = useTranslation('history', {
            keyPrefix: 'change',
        });

        return [
            {
                fieldName: 'deleted',
                renderValue: (value, old) => {
                    if (!isBoolean(value)) {
                        return '-';
                    }
                    return (
                        <DeletedStatus
                            deleted={value}
                            type={old ? 'secondary' : undefined}
                        />
                    );
                },
            },
            {
                fieldName: 'authEnabled',
                renderValue: (value) =>
                    isBoolean(value) ? tHistory(value ? 'yes' : 'no') : '-',
            },
            {
                fieldName: 'sex',
                renderValue: (value) =>
                    typeof value === 'string' ? tUser(`sex.${value}`) : '-',
            },
            {
                fieldName: 'roles',
                renderValue: (value) => (
                    <CollapsedList
                        values={toHistoryStrings(value)
                            .filter(isRole)
                            .map((role) => (
                                <RoleBadge key={role} role={role} />
                            ))}
                    />
                ),
            },
            {
                fieldName: 'regions',
                renderValue: (value) => (
                    <CollapsedList
                        values={toHistoryNamedEntities(value).map((region) => (
                            <RegionLink key={region.id} region={region} />
                        ))}
                    />
                ),
            },
        ];
    };
