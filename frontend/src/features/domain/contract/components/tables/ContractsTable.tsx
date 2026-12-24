import React, { useEffect } from 'react';

import { TableContainer, TableContainerProps } from 'components/tables';

import { PaginationConfig, SortingConfig } from 'features/search';

import {
    ContractDto,
    ContractFilteringConfig,
    ContractsSortVariant,
    useContractsQuery,
} from 'features/domain/contract';

import { useContractsTableColumns } from './useContractsTableColumns';

interface ContractsTableProps extends Omit<
    TableContainerProps<ContractDto>,
    'columns' | 'data'
> {
    filteringConfig?: ContractFilteringConfig;
    paginationConfig?: PaginationConfig;
    sortingConfig?: SortingConfig<ContractsSortVariant>;
    data?: ContractDto[];
    enableQuery?: boolean;
    showActions?: boolean;
}

export const ContractsTable: React.FC<ContractsTableProps> = ({
    filteringConfig,
    paginationConfig,
    sortingConfig,
    data,
    enableQuery = true,
    showActions = true,
    ...tableProps
}) => {
    const { data: contractsPage, isLoading: contractsLoading } =
        useContractsQuery(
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
    const columns = useContractsTableColumns({
        showActions,
        sortBy: sortingConfig?.sortBy,
        sortDirection: sortingConfig?.sortDirection,
    });

    useEffect(() => {
        paginationConfig?.setTotalMatches(contractsPage?.totalMatches);
    }, [contractsPage?.totalMatches, paginationConfig]);

    return (
        <TableContainer
            columns={columns}
            data={data ?? contractsPage?.contracts}
            loading={contractsLoading}
            pagination={paginationConfig?.config}
            onChange={(_, __, sorter) => {
                sortingConfig?.handleSorterChange(sorter);
            }}
            rowKey="id"
            {...tableProps}
        />
    );
};
