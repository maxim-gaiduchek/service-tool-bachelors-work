import React, { useEffect } from 'react';

import { TableContainer, TableContainerProps } from 'components/tables';

import { PaginationConfig, SortingConfig } from 'features/search';

import {
    TruckDto,
    TruckFilteringConfig,
    TrucksSortVariant,
    useTrucksQuery,
} from 'features/domain/truck';

import { useTrucksTableColumns } from './useTrucksTableColumns';

interface TrucksTableProps extends Omit<
    TableContainerProps<TruckDto>,
    'columns' | 'data'
> {
    filteringConfig?: TruckFilteringConfig;
    paginationConfig?: PaginationConfig;
    sortingConfig?: SortingConfig<TrucksSortVariant>;
    data?: TruckDto[];
    enableQuery?: boolean;
    showActions?: boolean;
}

export const TrucksTable: React.FC<TrucksTableProps> = ({
    filteringConfig,
    paginationConfig,
    sortingConfig,
    data,
    enableQuery = true,
    showActions = true,
    ...tableProps
}) => {
    const { data: trucksPage, isLoading: trucksLoading } = useTrucksQuery(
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
    const columns = useTrucksTableColumns({
        showActions,
        sortBy: sortingConfig?.sortBy,
        sortDirection: sortingConfig?.sortDirection,
    });

    useEffect(() => {
        paginationConfig?.setTotalMatches(trucksPage?.totalMatches);
    }, [trucksPage?.totalMatches, paginationConfig]);

    return (
        <TableContainer
            columns={columns}
            data={data ?? trucksPage?.trucks}
            loading={trucksLoading}
            pagination={paginationConfig?.config}
            onChange={(_, __, sorter) => {
                sortingConfig?.handleSorterChange(sorter);
            }}
            rowKey="id"
            {...tableProps}
        />
    );
};
