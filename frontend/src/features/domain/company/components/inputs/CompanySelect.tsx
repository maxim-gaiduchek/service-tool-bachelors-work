import React, { useState } from 'react';

import { HomeOutlined } from '@ant-design/icons';
import { Select, SelectProps } from 'antd';

import { LoadingLayout } from 'components/layout';
import { DeletedStatus } from 'components/text';
import { useDebounce } from 'hooks';

import { usePagination } from 'features/search';

import { CompanyDto, useCompaniesQuery } from 'features/domain/company';

export const CompanySelect: React.FC<SelectProps<number>> = ({
    loading,
    ...selectProps
}) => {
    const [searchName, setSearchName] = useState<string | undefined>();
    const { page, setPage, pageSize } = usePagination({
        initPage: 1,
        initPageSize: 100,
    });

    const {
        data: companiesPage,
        isLoading: companiesLoading,
        isFetching: companiesFetching,
    } = useCompaniesQuery({
        name: searchName,
        page,
        pageSize,
        sortBy: 'name',
        sortDirection: 'asc',
    });

    const [items, setItems] = useState<CompanyDto[]>([]);
    const [syncedPage, setSyncedPage] = useState<typeof companiesPage>();
    if (companiesPage && companiesPage !== syncedPage) {
        setSyncedPage(companiesPage);
        setItems(
            companiesPage.currentPage === 1
                ? companiesPage.companies
                : [...items, ...companiesPage.companies],
        );
    }
    const hasNextPage = companiesPage
        ? companiesPage.currentPage < companiesPage.totalPages
        : false;
    const onPopupScroll: SelectProps<number>['onPopupScroll'] = (e) => {
        const target = e.target as HTMLDivElement;
        const bottomGap =
            target.scrollHeight - (target.scrollTop + target.clientHeight);
        if (bottomGap < 24 && hasNextPage && !companiesFetching) {
            setPage((p) => p + 1);
        }
    };

    const debouncedSearch = useDebounce((value: string) => {
        setSearchName(value || undefined);
        setPage(1);
    }, 300);

    const companySelectOptions = items.map((company) => ({
        value: company.id,
        label: (
            <DeletedStatus deleted={company.deleted}>
                {company.name}
            </DeletedStatus>
        ),
    }));
    const onSearch = (searchValue: string) => {
        debouncedSearch(searchValue);
    };

    return (
        <Select
            prefix={<HomeOutlined />}
            options={companySelectOptions}
            loading={companiesLoading || loading}
            onPopupScroll={onPopupScroll}
            showSearch={{
                filterOption: false,
                onSearch,
            }}
            notFoundContent={
                (companiesLoading || loading) && <LoadingLayout size="small" />
            }
            {...selectProps}
        />
    );
};
