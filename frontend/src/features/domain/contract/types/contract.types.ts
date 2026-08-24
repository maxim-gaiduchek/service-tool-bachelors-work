export const UNIT_OWNERSHIP_TYPES = [
    'RENTAL',
    'SALE',
    'RENTAL_WITH_BUYOUT',
] as const;

export type UnitOwnershipType = (typeof UNIT_OWNERSHIP_TYPES)[number];

export const isUnitOwnershipType = (
    value: unknown,
): value is UnitOwnershipType =>
    typeof value === 'string' &&
    UNIT_OWNERSHIP_TYPES.includes(value as UnitOwnershipType);
