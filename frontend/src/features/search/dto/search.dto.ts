import { SortDirection, SortVariant } from 'features/search';

export interface Pagination {
    page?: number;
    pageSize?: number;
}

export interface Sorting<TSortBy extends SortVariant> {
    sortBy?: TSortBy;
    sortDirection?: SortDirection;
}

export type PaginationParams<TSortBy extends SortVariant> = Pagination &
    Sorting<TSortBy>;

export interface BaseSearchParams<
    TSortBy extends SortVariant,
> extends PaginationParams<TSortBy> {
    ids?: (number | string)[];
    createdAtMin?: string;
    createdAtMax?: string;
    updatedAtMin?: string;
    updatedAtMax?: string;
}

export interface BasePageDto {
    currentPage: number;
    totalPages: number;
    totalMatches: number;
}
