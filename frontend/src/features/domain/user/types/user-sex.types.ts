export const SEXES = ['MALE', 'FEMALE'] as const;

export type Sex = (typeof SEXES)[number];
