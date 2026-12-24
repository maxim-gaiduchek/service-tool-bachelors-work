import {
    BaseSearchParams,
    BaseSortVariant,
    SortVariant,
} from 'features/search';

export type UnitsSortVariant =
    | 'serialNumber'
    | 'model'
    | 'yearOfProduction'
    | 'deleted'
    | 'manufacturer'
    | 'equipmentType'
    | 'company'
    | 'location'
    | 'region'
    | 'contract'
    | BaseSortVariant;

export interface UnitsSearchParams<
    T extends SortVariant,
> extends BaseSearchParams<T> {
    serialNumber?: string;
    model?: string;
    modelIds?: number[];
    yearOfProductionMin?: number;
    yearOfProductionMax?: number;
    deleted?: boolean;
    manufacturerIds?: number[];
    equipmentTypeIds?: number[];
    contractIds?: number[];
    companyIds?: number[];
    locationIds?: number[];
    regionIds?: number[];
}
