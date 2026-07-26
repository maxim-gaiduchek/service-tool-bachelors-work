import { UnitType } from 'features/domain/unit';
import { TranslationMap } from 'features/lang';

export interface EquipmentTypeDto {
    id: number;
    names: TranslationMap;
    unitType: UnitType;
    descriptions?: TranslationMap;
    deleted: boolean;
}
