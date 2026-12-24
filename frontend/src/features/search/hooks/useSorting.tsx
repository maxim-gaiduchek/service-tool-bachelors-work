import { useState } from 'react';

import type { SorterResult } from 'antd/es/table/interface';
import { useSearchParams } from 'react-router-dom';

import {
    fromAntSortDirectionMap,
    MaybeSortDirection,
    SortDirection,
    SortVariant,
} from 'features/search';

interface UseSortingHook<TSortBy extends SortVariant> {
    initFromSearchParams?: boolean;
    initSortBy?: TSortBy;
    initSortDirection?: SortDirection;
}

interface SortableColumn<TSortBy extends SortVariant> {
    sortKey?: TSortBy;
}

export interface SortingConfig<TSortBy extends SortVariant> {
    sortBy: TSortBy;
    setSortBy: (sortBy: TSortBy) => void;
    sortDirection: MaybeSortDirection;
    setSortDirection: (sortDirection: MaybeSortDirection) => void;
    handleSorterChange: <T>(
        sorter: SorterResult<T> | SorterResult<T>[],
    ) => void;
}

export const useSorting = <TSortBy extends SortVariant>({
    initFromSearchParams = false,
    initSortBy,
    initSortDirection,
}: UseSortingHook<TSortBy> = {}): SortingConfig<TSortBy> => {
    const [searchParams] = useSearchParams();

    const [sortBy, setSortBy] = useState<TSortBy>(() => {
        if (initFromSearchParams) {
            return (searchParams.get('sortBy') ?? undefined) as TSortBy;
        }
        if (initSortBy) {
            return initSortBy;
        }
        return 'createdAt' as TSortBy;
    });

    const [sortDirection, setSortDirection] = useState<MaybeSortDirection>(
        () => {
            if (initFromSearchParams) {
                return (searchParams.get('sortDirection') ??
                    undefined) as MaybeSortDirection;
            }
            if (initSortDirection) {
                return initSortDirection;
            }
            return 'desc';
        },
    );

    const handleSorterChange = <T,>(
        sorter: SorterResult<T> | SorterResult<T>[],
    ) => {
        if (Array.isArray(sorter)) {
            return;
        }

        const column = sorter.column as SortableColumn<TSortBy> | undefined;

        setSortBy(column?.sortKey ?? (sorter.columnKey as TSortBy));
        setSortDirection(
            sorter.order ? fromAntSortDirectionMap[sorter.order] : undefined,
        );
    };

    return {
        sortBy,
        setSortBy,
        sortDirection,
        setSortDirection,
        handleSorterChange,
    };
};
