import React, { useEffect } from 'react';

import {
    HistoryChangeItemConfig,
    HistoryEntityType,
    useHistoryQuery,
} from 'features/domain/history';
import { usePagination } from 'features/search';

import { TableContainer } from 'components/tables';

import {
    HistoryTableActionConfig,
    useHistoryTableColumns,
} from './useHistoryTableColumns';

export interface HistoryTableProps<T> {
    entityId: number;
    entityType: HistoryEntityType;
    actionConfigs?: HistoryTableActionConfig[];
    changeItemConfigs?: HistoryChangeItemConfig<T>[];
    ns: string;
}

export const HistoryTable = <T,>({
    entityId,
    entityType,
    actionConfigs = [],
    changeItemConfigs = [],
    ns,
}: HistoryTableProps<T>) => {
    const actions = actionConfigs.map((config) => config.action);

    const paginationConfig = usePagination({
        initPageSize: 5,
    });
    const { data: historyPage, isLoading: loading } = useHistoryQuery({
        entityIds: [entityId],
        entityTypes: [entityType],
        actions,
        page: paginationConfig.page,
        pageSize: paginationConfig.pageSize,
    });
    const columns = useHistoryTableColumns({
        actionConfigs,
        changeItemConfigs,
        ns,
    });

    useEffect(() => {
        paginationConfig.setTotalMatches(historyPage?.totalMatches);
    }, [historyPage?.totalMatches, paginationConfig]);

    return (
        <TableContainer
            data={historyPage?.histories}
            pagination={paginationConfig.config}
            columns={columns}
            loading={loading}
        />
    );
};
