import { EquipmentTypeDto } from 'features/domain/equipment-type/dto';
import { fetchTranslationOrFallback, Lang } from 'features/lang';

export const equipmentTypesComparator = (
    a: EquipmentTypeDto,
    b: EquipmentTypeDto,
    lang: Lang,
) => {
    const aName = fetchTranslationOrFallback(a.names, lang);
    const bName = fetchTranslationOrFallback(b.names, lang);
    if (!aName) {
        return 0;
    }
    if (!bName) {
        return 1;
    }
    return aName.localeCompare(bName);
};
