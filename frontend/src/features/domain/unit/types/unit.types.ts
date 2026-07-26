export const UNIT_TYPES = ['FORKLIFT', 'FORKLIFT_COMPONENT'] as const;

export type UnitType = (typeof UNIT_TYPES)[number];
