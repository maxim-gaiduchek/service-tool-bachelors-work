export type SortVariant = string;
export type MaybeSortVariant<T extends SortVariant = SortVariant> =
    | T
    | undefined;

export type BaseSortVariant = 'id' | 'createdAt';
export type MaybeBaseSortVariant = BaseSortVariant | undefined;

export type SortDirection = 'asc' | 'desc';
export type MaybeSortDirection = SortDirection | undefined;
