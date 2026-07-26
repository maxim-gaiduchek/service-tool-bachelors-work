import { BaseSearchParams, BaseSortVariant } from 'features/search';

export type RegionsSortVariant = 'name' | 'deleted' | BaseSortVariant;

export interface RegionsSearchParams extends BaseSearchParams<RegionsSortVariant> {
    name?: string;
    deleted?: boolean;
}
