import React, { useEffect } from 'react';

import { TableContainer, TableContainerProps } from 'components/tables';

import { PaginationConfig, SortingConfig } from 'features/search';

import {
    ServiceRequestDto,
    ServiceRequestFilteringConfig,
    ServiceRequestsSortVariant,
    useServiceRequestsQuery,
} from 'features/domain/service-request';

import { useServiceRequestsTableColumns } from './useServiceRequestsTableColumns';

interface ServiceRequestsTableProps extends Omit<
    TableContainerProps<ServiceRequestDto>,
    'columns' | 'data'
> {
    filteringConfig?: ServiceRequestFilteringConfig;
    paginationConfig?: PaginationConfig;
    sortingConfig?: SortingConfig<ServiceRequestsSortVariant>;
    data?: ServiceRequestDto[];
    enableQuery?: boolean;
    showActions?: boolean;
    showUnitsSort?: boolean;
}

export const ServiceRequestsTable: React.FC<ServiceRequestsTableProps> = ({
    filteringConfig,
    paginationConfig,
    sortingConfig,
    data,
    enableQuery = true,
    showActions = true,
    showUnitsSort = true,
    ...tableProps
}) => {
    const { data: serviceRequestsPage, isLoading: serviceRequestsLoading } =
        useServiceRequestsQuery(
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
    const columns = useServiceRequestsTableColumns({
        showActions,
        excludeSorter: showUnitsSort ? [] : ['unit'],
        sortBy: sortingConfig?.sortBy,
        sortDirection: sortingConfig?.sortDirection,
    });

    useEffect(() => {
        paginationConfig?.setTotalMatches(serviceRequestsPage?.totalMatches);
    }, [serviceRequestsPage?.totalMatches, paginationConfig]);

    return (
        <TableContainer
            columns={columns}
            data={data ?? serviceRequestsPage?.serviceRequests}
            loading={serviceRequestsLoading}
            pagination={paginationConfig?.config}
            onChange={(_, __, sorter) => {
                sortingConfig?.handleSorterChange(sorter);
            }}
            rowKey="id"
            {...tableProps}
        />
    );
};
