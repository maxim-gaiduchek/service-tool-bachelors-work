import { UnitType } from 'features/domain/unit';
import { BaseSearchParams, BaseSortVariant } from 'features/search';

export type ManufacturersSortVariant = 'unitType' | 'deleted' | BaseSortVariant;

export interface ManufacturersSearchParams extends BaseSearchParams<ManufacturersSortVariant> {
    unitTypes?: UnitType[];
    deleted?: boolean | null;
}
