import React, { useEffect } from 'react';

import {
    useWorkersQuery,
    WorkerFilteringConfig,
    WorkersSortVariant,
} from 'features/domain/worker';
import { PaginationConfig, SortingConfig } from 'features/search';

import { TableContainer } from 'components/tables';

import { useWorkersTableColumns } from './useWorkersTableColumns';

interface WorkersTableProps {
    filteringConfig?: WorkerFilteringConfig;
    paginationConfig?: PaginationConfig;
    sortingConfig?: SortingConfig<WorkersSortVariant>;
}

export const WorkersTable: React.FC<WorkersTableProps> = ({
    filteringConfig,
    paginationConfig,
    sortingConfig,
}) => {
    const {
        data: workersPage,
        isLoading: workersLoading,
        refetch: refetchWorkers,
    } = useWorkersQuery({
        ...filteringConfig?.filterParams,
        page: paginationConfig?.page,
        pageSize: paginationConfig?.pageSize,
        sortBy: sortingConfig?.sortBy,
        sortDirection: sortingConfig?.sortDirection,
    });

    const columns = useWorkersTableColumns({
        sortBy: sortingConfig?.sortBy,
        sortDirection: sortingConfig?.sortDirection,
    });

    useEffect(() => {
        refetchWorkers();
    }, [
        refetchWorkers,
        filteringConfig?.filterParams,
        paginationConfig?.page,
        paginationConfig?.pageSize,
        sortingConfig?.sortBy,
        sortingConfig?.sortDirection,
    ]);
    useEffect(() => {
        paginationConfig?.setTotalMatches(workersPage?.totalMatches);
    }, [workersPage?.totalMatches, paginationConfig]);

    return (
        <TableContainer
            columns={columns}
            data={workersPage?.workers}
            loading={workersLoading}
            pagination={paginationConfig?.config}
            onChange={(_, __, sorter) => {
                sortingConfig?.handleSorterChange(sorter);
            }}
        />
    );
};
