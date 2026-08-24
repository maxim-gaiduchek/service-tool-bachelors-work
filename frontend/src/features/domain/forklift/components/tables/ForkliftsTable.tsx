import React, { useEffect } from 'react';

import {
    ForkliftDto,
    ForkliftsSortVariant,
    useForkliftsQuery,
} from 'features/domain/forklift';
import { ForkliftFilteringConfig } from 'features/domain/forklift/hooks';
import { PaginationConfig, SortingConfig } from 'features/search';

import { TableContainer, TableContainerProps } from 'components/tables';

import { useForkliftsTableColumns } from './useForkliftsTableColumns';

interface ForkliftsTableProps extends Omit<
    TableContainerProps<ForkliftDto>,
    'columns' | 'data'
> {
    filteringConfig?: ForkliftFilteringConfig;
    paginationConfig?: PaginationConfig;
    sortingConfig?: SortingConfig<ForkliftsSortVariant>;
    data?: ForkliftDto[];
    enableQuery?: boolean;
    showActions?: boolean;
}

export const ForkliftsTable: React.FC<ForkliftsTableProps> = ({
    filteringConfig,
    paginationConfig,
    sortingConfig,
    data,
    enableQuery = true,
    showActions = true,
    ...tableProps
}) => {
    const {
        data: forkliftsPage,
        isLoading: forkliftsLoading,
        refetch: refetchForklifts,
    } = useForkliftsQuery(
        {
            ...filteringConfig?.filterParams,
            page: paginationConfig?.page,
            pageSize: paginationConfig?.pageSize,
            sortBy: sortingConfig?.sortBy,
            sortDirection: sortingConfig?.sortDirection,
        },
        enableQuery,
    );
    const columns = useForkliftsTableColumns({
        showActions,
        sortBy: sortingConfig?.sortBy,
        sortDirection: sortingConfig?.sortDirection,
    });

    useEffect(() => {
        refetchForklifts();
    }, [
        refetchForklifts,
        filteringConfig?.filterParams,
        paginationConfig?.page,
        paginationConfig?.pageSize,
        sortingConfig?.sortBy,
        sortingConfig?.sortDirection,
    ]);
    useEffect(() => {
        paginationConfig?.setTotalMatches(forkliftsPage?.totalMatches);
    }, [forkliftsPage?.totalMatches, paginationConfig]);

    return (
        <TableContainer
            columns={columns}
            data={data ?? forkliftsPage?.forklifts}
            loading={forkliftsLoading}
            pagination={paginationConfig?.config}
            onChange={(_, __, sorter) => {
                sortingConfig?.handleSorterChange(sorter);
            }}
            rowKey="id"
            {...tableProps}
        />
    );
};
