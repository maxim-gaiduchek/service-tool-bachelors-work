import { BaseSearchParams, BaseSortVariant } from 'features/search';

import { UnitType } from 'features/domain/unit';

export type ModelsSortVariant =
    'name' | 'manufacturer' | 'unitType' | 'deleted' | BaseSortVariant;

export interface ModelsSearchParams extends BaseSearchParams<ModelsSortVariant> {
    name?: string;
    manufacturerIds?: number[];
    unitTypes?: UnitType[];
    deleted?: boolean | null;
}
