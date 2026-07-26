import React, { useEffect } from 'react';

import {
    ForkliftComponentDto,
    ForkliftComponentFilteringConfig,
    ForkliftComponentsSortVariant,
    useForkliftComponentsQuery,
} from 'features/domain/forklift-component';
import { useForkliftComponentsTableColumns } from './useForkliftComponentsTableColumns';
import { TableContainer, TableContainerProps } from 'components/tables';
import { PaginationConfig, SortingConfig } from 'features/search';

interface ForkliftComponentsTableProps extends Omit<
    TableContainerProps<ForkliftComponentDto>,
    'columns' | 'data'
> {
    filteringConfig?: ForkliftComponentFilteringConfig;
    paginationConfig?: PaginationConfig;
    sortingConfig?: SortingConfig<ForkliftComponentsSortVariant>;
    data?: ForkliftComponentDto[];
    enableQuery?: boolean;
    showActions?: boolean;
    showForkliftSort?: boolean;
}

export const ForkliftComponentsTable: React.FC<
    ForkliftComponentsTableProps
> = ({
    filteringConfig,
    paginationConfig,
    sortingConfig,
    data,
    enableQuery = true,
    showActions = true,
    showForkliftSort = true,
    ...tableProps
}) => {
    const {
        data: forkliftComponentsPage,
        isLoading: forkliftComponentsLoading,
        refetch: refetchForkliftComponents,
    } = useForkliftComponentsQuery(
        {
            ...filteringConfig?.filterParams,
            page: paginationConfig?.page,
            pageSize: paginationConfig?.pageSize,
            sortBy: sortingConfig?.sortBy,
            sortDirection: sortingConfig?.sortDirection,
        },
        enableQuery,
    );
    const columns = useForkliftComponentsTableColumns({
        showActions,
        excludeSorter: showForkliftSort ? [] : ['forklift'],
        sortBy: sortingConfig?.sortBy,
        sortDirection: sortingConfig?.sortDirection,
    });

    useEffect(() => {
        refetchForkliftComponents();
    }, [
        refetchForkliftComponents,
        filteringConfig?.filterParams,
        paginationConfig?.page,
        paginationConfig?.pageSize,
        sortingConfig?.sortBy,
        sortingConfig?.sortDirection,
    ]);
    useEffect(() => {
        paginationConfig?.setTotalMatches(forkliftComponentsPage?.totalMatches);
    }, [forkliftComponentsPage?.totalMatches, paginationConfig]);

    return (
        <TableContainer
            columns={columns}
            data={data ?? forkliftComponentsPage?.forkliftComponents}
            loading={forkliftComponentsLoading}
            pagination={paginationConfig?.config}
            onChange={(_, __, sorter) => {
                sortingConfig?.handleSorterChange(sorter);
            }}
            rowKey="id"
            {...tableProps}
        />
    );
};
