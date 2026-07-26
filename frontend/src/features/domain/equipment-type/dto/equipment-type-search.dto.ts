import { UnitType } from 'features/domain/unit';
import { BaseSearchParams, BaseSortVariant } from 'features/search';

export type EquipmentTypesSortVariant =
    | 'unitType'
    | 'deleted'
    | BaseSortVariant;

export interface EquipmentTypesSearchParams extends BaseSearchParams<EquipmentTypesSortVariant> {
    unitTypes?: UnitType[];
    deleted?: boolean | null;
}
