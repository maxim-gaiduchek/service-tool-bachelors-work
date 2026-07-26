import { SortDirection } from 'features/search';

export const fromAntSortDirectionMap: Record<
    'ascend' | 'descend',
    SortDirection
> = {
    ascend: 'asc',
    descend: 'desc',
} as const;

export const toAntSortDirectionMap: Record<
    SortDirection,
    'ascend' | 'descend'
> = {
    asc: 'ascend',
    desc: 'descend',
} as const;
