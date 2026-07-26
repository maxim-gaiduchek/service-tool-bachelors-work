export const UNIT_OWNERSHIP_TYPES = [
    'RENTAL',
    'SALE',
    'RENTAL_WITH_BUYOUT',
] as const;

export type UnitOwnershipType = (typeof UNIT_OWNERSHIP_TYPES)[number];
