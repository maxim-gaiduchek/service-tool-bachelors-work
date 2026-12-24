export const USER_REGISTRATION_TYPES = [
    'NONE',
    'USER_REGISTRATION',
    'AUTHORITY_REGISTRATION',
] as const;

export type UserRegistrationType = (typeof USER_REGISTRATION_TYPES)[number];
