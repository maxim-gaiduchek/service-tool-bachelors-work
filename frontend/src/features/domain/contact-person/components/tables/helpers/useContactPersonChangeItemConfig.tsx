import React from 'react';

import { useTranslation } from 'react-i18next';

import { CollapsedList } from 'components/containers';
import { DeletedStatus } from 'components/text';

import { isBoolean } from 'features/common';

import { CompanyLink } from 'features/domain/company';
import {
    HistoryTableProps,
    isHistoryNamedEntity,
    toHistoryNamedEntities,
} from 'features/domain/history';
import { LocationLink } from 'features/domain/location';

interface ContactPersonHistoryValues {
    sex: string;
    authEnabled: boolean;
    deleted: boolean;
    company: unknown;
    locations: unknown[];
}

export const useContactPersonChangeItemConfig =
    (): HistoryTableProps<ContactPersonHistoryValues>['changeItemConfigs'] => {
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
            {
                fieldName: 'locations',
                renderValue: (value) => (
                    <CollapsedList
                        values={toHistoryNamedEntities(value).map(
                            (location) => (
                                <LocationLink
                                    key={location.id}
                                    location={location}
                                />
                            ),
                        )}
                    />
                ),
            },
        ];
    };
