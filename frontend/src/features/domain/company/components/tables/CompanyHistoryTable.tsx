import React from 'react';

import { useTranslation } from 'react-i18next';

import { DeletedStatus } from 'components/text';

import { isBoolean } from 'features/common';

import { CompanyDto } from 'features/domain/company';
import { useCustomFieldsHistoryActionConfig } from 'features/domain/custom-field';
import {
    HistoryChangeItemConfig,
    HistorySection,
    HistoryTable,
    HistoryTableActionConfig,
} from 'features/domain/history';
import { WORKER_ROLES } from 'features/domain/user';

interface CompanyHistoryTableProps {
    company: CompanyDto;
}

export const CompanyHistoryTable: React.FC<CompanyHistoryTableProps> = ({
    company,
}) => {
    const { t } = useTranslation();
    const ns = 'company:page.detail.history.table';
    const customFieldsActionConfig = useCustomFieldsHistoryActionConfig();

    const actionConfigs: HistoryTableActionConfig[] = [
        { action: 'CREATE_COMPANY' },
        { action: 'UPDATE_COMPANY' },
        { action: 'DELETE_COMPANY' },
        customFieldsActionConfig,
    ];
    const changeItemConfigs: HistoryChangeItemConfig<CompanyDto>[] = [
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
                entityId={company.id}
                entityType="COMPANY"
                actionConfigs={actionConfigs}
                changeItemConfigs={changeItemConfigs}
                ns={ns}
            />
        </HistorySection>
    );
};
