import { UNIT_TYPES, UnitDto, UnitType } from 'features/domain/unit';

export const unitTypesComparator = (a: UnitType, b: UnitType) =>
    UNIT_TYPES.indexOf(a) - UNIT_TYPES.indexOf(b);

export const toTypeToUnitsMap = (
    units: UnitDto[] = [],
): Map<UnitType, UnitDto[]> => {
    const map = new Map<UnitType, UnitDto[]>();
    units.forEach((unit) => {
        const list = map.get(unit.type) ?? [];
        list.push(unit);
        map.set(unit.type, list);
    });
    return map;
};
