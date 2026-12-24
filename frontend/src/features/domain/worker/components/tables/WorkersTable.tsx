import React, { useEffect } from 'react';

import { TableContainer, TableContainerProps } from 'components/tables';

import { PaginationConfig, SortingConfig } from 'features/search';

import {
    useWorkersQuery,
    WorkerDto,
    WorkerFilteringConfig,
    WorkersSortVariant,
} from 'features/domain/worker';

import { useWorkersTableColumns } from './useWorkersTableColumns';

interface WorkersTableProps extends Omit<
    TableContainerProps<WorkerDto>,
    'columns' | 'data'
> {
    filteringConfig?: WorkerFilteringConfig;
    paginationConfig?: PaginationConfig;
    sortingConfig?: SortingConfig<WorkersSortVariant>;
    data?: WorkerDto[];
    enableQuery?: boolean;
    showActions?: boolean;
}

export const WorkersTable: React.FC<WorkersTableProps> = ({
    filteringConfig,
    paginationConfig,
    sortingConfig,
    data,
    enableQuery = true,
    showActions = true,
    ...tableProps
}) => {
    const { data: workersPage, isLoading: workersLoading } = useWorkersQuery(
        {
            ...filteringConfig?.filterParams,
            page: paginationConfig?.page,
            pageSize: paginationConfig?.pageSize,
            sortBy: sortingConfig?.sortBy,
            sortDirection: sortingConfig?.sortDirection,
        },
        enableQuery,
        'always',
    );

    const columns = useWorkersTableColumns({
        showActions,
        sortBy: sortingConfig?.sortBy,
        sortDirection: sortingConfig?.sortDirection,
    });

    useEffect(() => {
        if (enableQuery) {
            paginationConfig?.setTotalMatches(workersPage?.totalMatches);
        }
    }, [enableQuery, workersPage?.totalMatches, paginationConfig]);

    return (
        <TableContainer
            columns={columns}
            data={data ?? workersPage?.workers}
            loading={enableQuery && workersLoading}
            pagination={paginationConfig?.config}
            onChange={(_, __, sorter) => {
                sortingConfig?.handleSorterChange(sorter);
            }}
            rowKey="id"
            {...tableProps}
        />
    );
};
