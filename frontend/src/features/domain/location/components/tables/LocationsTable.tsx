import React, { useEffect } from 'react';

import { TableContainer, TableContainerProps } from 'components/tables';

import { PaginationConfig, SortingConfig } from 'features/search';

import {
    LocationDto,
    LocationFilteringConfig,
    LocationsSortVariant,
    useLocationsQuery,
} from 'features/domain/location';

import { useLocationsTableColumns } from './useLocationsTableColumns';

interface LocationsTableProps extends Omit<
    TableContainerProps<LocationDto>,
    'columns' | 'data'
> {
    filteringConfig?: LocationFilteringConfig;
    paginationConfig?: PaginationConfig;
    sortingConfig?: SortingConfig<LocationsSortVariant>;
    data?: LocationDto[];
    enableQuery?: boolean;
    showActions?: boolean;
    showRegionSort?: boolean;
}

export const LocationsTable: React.FC<LocationsTableProps> = ({
    filteringConfig,
    paginationConfig,
    sortingConfig,
    data,
    enableQuery = true,
    showActions = true,
    showRegionSort = true,
    ...tableProps
}) => {
    const { data: locationsPage, isLoading: locationsLoading } =
        useLocationsQuery(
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
    const columns = useLocationsTableColumns({
        showActions,
        showRegionSort,
        sortBy: sortingConfig?.sortBy,
        sortDirection: sortingConfig?.sortDirection,
    });

    useEffect(() => {
        paginationConfig?.setTotalMatches(locationsPage?.totalMatches);
    }, [locationsPage?.totalMatches, paginationConfig]);

    return (
        <TableContainer
            columns={columns}
            data={data ?? locationsPage?.locations}
            loading={locationsLoading}
            pagination={paginationConfig?.config}
            onChange={(_, __, sorter) => {
                sortingConfig?.handleSorterChange(sorter);
            }}
            rowKey="id"
            {...tableProps}
        />
    );
};
