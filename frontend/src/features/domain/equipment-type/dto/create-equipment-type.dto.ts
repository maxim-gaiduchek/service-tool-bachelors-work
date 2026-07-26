import { UnitType } from 'features/domain/unit';
import { TranslationMap } from 'features/lang';

export interface CreateEquipmentTypeDto {
    names: TranslationMap;
    unitType: UnitType;
    descriptions?: TranslationMap;
}
