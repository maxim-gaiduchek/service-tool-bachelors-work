import React, { useEffect, useMemo } from 'react';

import { TableProps, Typography } from 'antd';
import { PATHS } from 'app/router/paths';
import { useTranslation } from 'react-i18next';

import { TableContainer } from 'components/tables';
import { EntityBadge } from 'components/text';

import dayjs from 'features/dates';
import { usePagination } from 'features/search';

import {
    HistoryDto,
    HistoryEntityType,
    useHistoryQuery,
} from 'features/domain/history';

const ENTITY_PATHS: Partial<Record<HistoryEntityType, (id: number) => string>> =
    {
        TRUCK: PATHS.TRUCKS.DETAIL,
        ATTACHMENT: PATHS.TRUCKS.ATTACHMENTS.DETAIL,
        CONTRACT: PATHS.COMPANIES.CONTRACTS.DETAIL,
        SERVICE_REQUEST: PATHS.SERVICE.REQUESTS.DETAIL,
        WORKER: PATHS.SERVICE.WORKERS.DETAIL,
        CONTACT_PERSON: PATHS.COMPANIES.CONTACT_PEOPLE.DETAIL,
        COMPANY: PATHS.COMPANIES.DETAIL,
        LOCATION: PATHS.LOCATIONS.DETAIL,
        REGION: PATHS.REGIONS.DETAIL,
    };

interface UserActionsHistoryTableProps {
    userId: number;
}

export const UserActionsHistoryTable: React.FC<
    UserActionsHistoryTableProps
> = ({ userId }) => {
    const { t } = useTranslation('history');

    const paginationConfig = usePagination({
        initPageSize: 5,
    });
    const { data: historyPage, isLoading: loading } = useHistoryQuery({
        createdByUserIds: [userId],
        page: paginationConfig.page,
        pageSize: paginationConfig.pageSize,
    });

    useEffect(() => {
        paginationConfig.setTotalMatches(historyPage?.totalMatches);
    }, [historyPage?.totalMatches, paginationConfig]);

    const columns = useMemo(
        () =>
            [
                {
                    key: 'title',
                    title: t('table.columns.title'),
                    dataIndex: 'action',
                    render: (_, history) => (
                        <Typography.Text strong>
                            {t(`historyAction.${history.action}`)}
                        </Typography.Text>
                    ),
                },
                {
                    key: 'entity',
                    title: t('table.columns.entity'),
                    render: (_, history) => {
                        const buildPath = ENTITY_PATHS[history.entityType];
                        const label = `${t(`entityType.${history.entityType}`)} #${history.entityId}`;
                        return buildPath ? (
                            <EntityBadge to={buildPath(history.entityId)}>
                                {label}
                            </EntityBadge>
                        ) : (
                            label
                        );
                    },
                },
                {
                    key: 'createdAt',
                    title: t('table.columns.createdAt'),
                    dataIndex: 'createdAt',
                    render: (createdAt: string) =>
                        dayjs(createdAt).format('L LT'),
                },
            ] satisfies TableProps<HistoryDto>['columns'],
        [t],
    );

    return (
        <TableContainer
            data={historyPage?.histories}
            pagination={paginationConfig.config}
            columns={columns}
            loading={loading}
        />
    );
};
