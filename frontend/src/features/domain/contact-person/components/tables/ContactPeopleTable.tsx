import React, { useEffect } from 'react';

import { TableContainer, TableContainerProps } from 'components/tables';

import { PaginationConfig, SortingConfig } from 'features/search';

import {
    ContactPeopleSortVariant,
    ContactPersonDto,
    ContactPersonFilteringConfig,
    useContactPeopleQuery,
} from 'features/domain/contact-person';

import { useContactPeopleTableColumns } from './useContactPeopleTableColumns';

interface ContactPeopleTableProps extends Omit<
    TableContainerProps<ContactPersonDto>,
    'columns' | 'data'
> {
    filteringConfig?: ContactPersonFilteringConfig;
    paginationConfig?: PaginationConfig;
    sortingConfig?: SortingConfig<ContactPeopleSortVariant>;
    showLocationSort?: boolean;
    showCompanySort?: boolean;
    data?: ContactPersonDto[];
    enableQuery?: boolean;
    showActions?: boolean;
}

export const ContactPeopleTable: React.FC<ContactPeopleTableProps> = ({
    filteringConfig,
    paginationConfig,
    sortingConfig,
    showLocationSort = true,
    showCompanySort = true,
    data,
    enableQuery = true,
    showActions = true,
    ...tableProps
}) => {
    const { data: contactPeoplePage, isLoading: contactPeopleLoading } =
        useContactPeopleQuery(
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

    const columns = useContactPeopleTableColumns({
        showActions,
        excludeSorter: [
            ...(showLocationSort ? [] : ['location']),
            ...(showCompanySort ? [] : ['company']),
        ],
        sortBy: sortingConfig?.sortBy,
        sortDirection: sortingConfig?.sortDirection,
    });

    useEffect(() => {
        if (enableQuery) {
            paginationConfig?.setTotalMatches(contactPeoplePage?.totalMatches);
        }
    }, [enableQuery, contactPeoplePage?.totalMatches, paginationConfig]);

    return (
        <TableContainer
            columns={columns}
            data={data ?? contactPeoplePage?.contactPeople}
            loading={enableQuery && contactPeopleLoading}
            pagination={paginationConfig?.config}
            onChange={(_, __, sorter) => {
                sortingConfig?.handleSorterChange(sorter);
            }}
            rowKey="id"
            {...tableProps}
        />
    );
};
