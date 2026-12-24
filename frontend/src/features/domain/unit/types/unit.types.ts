export const UNIT_TYPES = ['TRUCK', 'ATTACHMENT'] as const;

export type UnitType = (typeof UNIT_TYPES)[number];
