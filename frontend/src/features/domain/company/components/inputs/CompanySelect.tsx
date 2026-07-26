import React, { useEffect, useState } from 'react';

import { HomeOutlined } from '@ant-design/icons';
import { Select, SelectProps } from 'antd';
import { CompanyDto, useCompaniesQuery } from 'features/domain/company';
import { usePagination } from 'features/search';

import { LoadingLayout } from 'components/layout';
import { DeletedStatus } from 'components/text';
import { useDebounce } from 'hooks';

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

    useEffect(() => {
        if (!companiesPage) {
            return;
        }
        setItems((prev) =>
            page === 1
                ? companiesPage.companies
                : [...prev, ...companiesPage.companies],
        );
    }, [companiesPage, page]);

    const debouncedSearch = useDebounce((value: string) => {
        setSearchName(value);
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
