import { useEffect, useState } from 'react';

import { useSearchParams } from 'react-router-dom';

import {
    SortDirection,
    SortVariant,
    usePagination,
    useSorting,
} from 'features/search';
import { FilteringConfig } from 'features/search/hooks/useFiltering';

export interface UseSearchProps<
    TSortVariants extends SortVariant,
    TSearchParams extends object = object,
> {
    initPage?: number;
    initPageSize?: number;
    initSortBy?: TSortVariants;
    initSortDirection?: SortDirection;
    initFromSearchParams?: boolean;
    filteringConfig: FilteringConfig<TSearchParams>;
    updateSearchParams?: boolean;
}

export const useSearch = <
    TSortVariants extends SortVariant,
    TSearchParams extends object = object,
>({
    initPage,
    initPageSize,
    initSortBy,
    initSortDirection,
    initFromSearchParams = true,
    filteringConfig,
    updateSearchParams = true,
}: UseSearchProps<TSortVariants, TSearchParams>) => {
    const [, setSearchParams] = useSearchParams();

    const paginationConfig = usePagination({
        initPage,
        initPageSize,
        initFromSearchParams,
    });
    const sortingConfig = useSorting<TSortVariants>({
        initSortBy,
        initSortDirection,
        initFromSearchParams,
    });

    const filterKey = JSON.stringify(filteringConfig.filterParams);
    const [appliedFilterKey, setAppliedFilterKey] = useState(filterKey);
    if (filterKey !== appliedFilterKey) {
        setAppliedFilterKey(filterKey);
        paginationConfig.setPage(1);
    }

    useEffect(() => {
        if (!updateSearchParams) {
            return;
        }
        setSearchParams(
            {
                ...Object.fromEntries(
                    Object.entries(filteringConfig.filterParams)
                        .filter(([__, value]) => !!value)
                        .map(([key, value]) => {
                            if (Array.isArray(value)) {
                                return [key, value.map(String)];
                            }
                            return [key, String(value)];
                        }),
                ),
                page: String(paginationConfig.page),
                pageSize: String(paginationConfig.pageSize),
                ...(sortingConfig.sortBy
                    ? {
                          sortBy: sortingConfig.sortBy,
                      }
                    : {}),
                ...(sortingConfig.sortDirection
                    ? {
                          sortDirection: sortingConfig.sortDirection,
                      }
                    : {}),
            },
            { replace: true },
        );
    }, [
        filteringConfig.filterParams,
        paginationConfig.page,
        paginationConfig.pageSize,
        setSearchParams,
        sortingConfig.sortBy,
        sortingConfig.sortDirection,
        updateSearchParams,
    ]);

    return {
        paginationConfig,
        sortingConfig,
    };
};
