import { Dispatch, SetStateAction, useMemo, useState } from 'react';

import { TablePaginationConfig } from 'antd';
import { useSearchParams } from 'react-router-dom';

interface UsePaginationHook {
    initFromSearchParams?: boolean;
    initPage?: number;
    initPageSize?: number;
}

export interface PaginationConfig {
    page: number;
    setPage: Dispatch<SetStateAction<number>>;
    pageSize: number;
    setPageSize: Dispatch<SetStateAction<number>>;
    totalMatches: number | undefined;
    setTotalMatches: Dispatch<SetStateAction<number | undefined>>;
    config: TablePaginationConfig | false;
}

export const usePagination = ({
    initFromSearchParams = false,
    initPage,
    initPageSize,
}: UsePaginationHook = {}): PaginationConfig => {
    const [searchParams] = useSearchParams();

    const [page, setPage] = useState<number>(() => {
        if (initFromSearchParams) {
            return Number(searchParams.get('page') ?? 1);
        }
        if (initPage && initPage > 0) {
            return initPage;
        }
        return 1;
    });
    const [pageSize, setPageSize] = useState<number>(() => {
        if (initFromSearchParams) {
            return Number(searchParams.get('pageSize') ?? 20);
        }
        if (initPageSize && initPageSize > 0) {
            return initPageSize;
        }
        return 20;
    });
    const [totalMatches, setTotalMatches] = useState<number | undefined>();

    const onPaginationChange = (newPage: number, newPageSize: number) => {
        setPage(newPage);
        setPageSize(newPageSize);
    };

    const paginationConfig = useMemo<TablePaginationConfig | false>(() => {
        if (!page || !totalMatches) {
            return false;
        }
        return {
            current: page,
            total: totalMatches,
            pageSize,
            onChange: onPaginationChange,
        };
    }, [page, pageSize, totalMatches]);

    return {
        page,
        setPage,
        pageSize,
        setPageSize,
        totalMatches,
        setTotalMatches,
        config: paginationConfig,
    };
};
