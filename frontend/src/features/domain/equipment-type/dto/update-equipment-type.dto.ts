import { UnitType } from 'features/domain/unit';
import { TranslationMap } from 'features/lang';

export interface UpdateEquipmentTypeDto {
    names: TranslationMap;
    unitType: UnitType;
    descriptions?: TranslationMap;
}
