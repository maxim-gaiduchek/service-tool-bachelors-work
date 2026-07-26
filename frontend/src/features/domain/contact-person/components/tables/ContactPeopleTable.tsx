import React, { useEffect } from 'react';

import {
    ContactPeopleSortVariant,
    ContactPersonFilteringConfig,
    useContactPeopleQuery,
} from 'features/domain/contact-person';
import { PaginationConfig, SortingConfig } from 'features/search';

import { TableContainer } from 'components/tables';

import { useContactPeopleTableColumns } from './useContactPeopleTableColumns';

interface ContactPeopleTableProps {
    filteringConfig?: ContactPersonFilteringConfig;
    paginationConfig?: PaginationConfig;
    sortingConfig?: SortingConfig<ContactPeopleSortVariant>;
    showLocationSort?: boolean;
    showCompanySort?: boolean;
}

export const ContactPeopleTable: React.FC<ContactPeopleTableProps> = ({
    filteringConfig,
    paginationConfig,
    sortingConfig,
    showLocationSort = true,
    showCompanySort = true,
}) => {
    const {
        data: contactPeoplePage,
        isLoading: contactPeopleLoading,
        refetch: refetchContactPeople,
    } = useContactPeopleQuery({
        ...filteringConfig?.filterParams,
        page: paginationConfig?.page,
        pageSize: paginationConfig?.pageSize,
        sortBy: sortingConfig?.sortBy,
        sortDirection: sortingConfig?.sortDirection,
    });

    const columns = useContactPeopleTableColumns({
        excludeSorter: [
            ...(showLocationSort ? [] : ['location']),
            ...(showCompanySort ? [] : ['company']),
        ],
        sortBy: sortingConfig?.sortBy,
        sortDirection: sortingConfig?.sortDirection,
    });

    useEffect(() => {
        refetchContactPeople();
    }, [
        refetchContactPeople,
        filteringConfig?.filterParams,
        paginationConfig?.page,
        paginationConfig?.pageSize,
        sortingConfig?.sortBy,
        sortingConfig?.sortDirection,
    ]);
    useEffect(() => {
        paginationConfig?.setTotalMatches(contactPeoplePage?.totalMatches);
    }, [contactPeoplePage?.totalMatches, paginationConfig]);

    return (
        <TableContainer
            columns={columns}
            data={contactPeoplePage?.contactPeople}
            loading={contactPeopleLoading}
            pagination={paginationConfig?.config}
            onChange={(_, __, sorter) => {
                sortingConfig?.handleSorterChange(sorter);
            }}
        />
    );
};
