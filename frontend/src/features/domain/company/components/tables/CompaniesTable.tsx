import React, { useEffect } from 'react';

import { TableContainer } from 'components/tables';

import { PaginationConfig, SortingConfig } from 'features/search';

import {
    CompaniesFilteringConfig,
    CompaniesSortVariant,
    useCompaniesQuery,
} from 'features/domain/company';

import { useCompaniesTableColumns } from './useCompaniesTableColumns';

interface CompaniesTableProps {
    filteringConfig?: CompaniesFilteringConfig;
    paginationConfig?: PaginationConfig;
    sortingConfig?: SortingConfig<CompaniesSortVariant>;
}

export const CompaniesTable: React.FC<CompaniesTableProps> = ({
    filteringConfig,
    paginationConfig,
    sortingConfig,
}) => {
    const { data: companiesPage, isLoading: companiesLoading } =
        useCompaniesQuery(
            {
                ...filteringConfig?.filterParams,
                page: paginationConfig?.page,
                pageSize: paginationConfig?.pageSize,
                sortBy: sortingConfig?.sortBy,
                sortDirection: sortingConfig?.sortDirection,
            },
            true,
            'always',
        );
    const columns = useCompaniesTableColumns({
        sortBy: sortingConfig?.sortBy,
        sortDirection: sortingConfig?.sortDirection,
    });

    useEffect(() => {
        paginationConfig?.setTotalMatches(companiesPage?.totalMatches);
    }, [companiesPage?.totalMatches, paginationConfig]);

    return (
        <TableContainer
            columns={columns}
            data={companiesPage?.companies}
            loading={companiesLoading}
            pagination={paginationConfig?.config}
            onChange={(_, __, sorter) => {
                if (!Array.isArray(sorter)) {
                    sortingConfig?.handleSorterChange(sorter);
                }
            }}
        />
    );
};
