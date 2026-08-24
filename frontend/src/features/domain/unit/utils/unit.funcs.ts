import {
    UNIT_TYPES,
    UnitBaseInfoDto,
    UnitDto,
    UnitType,
} from 'features/domain/unit';

export const unitTypesComparator = (a: UnitType, b: UnitType) =>
    UNIT_TYPES.indexOf(a) - UNIT_TYPES.indexOf(b);

export const toTypeToUnitsMap = (
    units: (UnitDto | UnitBaseInfoDto)[] = [],
): Map<UnitType, (UnitDto | UnitBaseInfoDto)[]> => {
    const map = new Map<UnitType, (UnitDto | UnitBaseInfoDto)[]>();
    units.forEach((unit) => {
        const list = map.get(unit.type) ?? [];
        list.push(unit);
        map.set(unit.type, list);
    });
    return map;
};

export const isUnitBaseInfoDto = (value: unknown): value is UnitBaseInfoDto => {
    if (typeof value !== 'object' || value === null) {
        return false;
    }
    const unit = value as Partial<UnitBaseInfoDto>;
    return (
        typeof unit.id === 'number' &&
        typeof unit.serialNumber === 'string' &&
        typeof unit.model === 'string' &&
        typeof unit.type === 'string' &&
        typeof unit.deleted === 'boolean'
    );
};

export const isUnitDto = (value: unknown): value is UnitDto => {
    if (!isUnitBaseInfoDto(value)) {
        return false;
    }
    const unit = value as Partial<UnitDto>;
    return (
        typeof unit.yearOfProduction === 'number' &&
        typeof unit.description === 'string' &&
        typeof unit.manufacturer === 'object' &&
        unit.manufacturer !== null &&
        typeof unit.equipmentType === 'object' &&
        unit.equipmentType !== null &&
        typeof unit.location === 'object' &&
        unit.location !== null
    );
};
