import { UserDto } from 'features/domain/user/dto';

export const ROLES = [
    'ROLE_ADMIN',
    'ROLE_SERVICE_COORDINATOR',
    'ROLE_SERVICE_MANAGER',
    'ROLE_COMPANY_CONTACT_PERSON',
] as const;

export type Role = (typeof ROLES)[number];

export const WORKER_ROLES: Role[] = [
    'ROLE_ADMIN',
    'ROLE_SERVICE_COORDINATOR',
    'ROLE_SERVICE_MANAGER',
] as const;

export const USER_MANAGEMENT_ROLES: Role[] = [
    'ROLE_ADMIN',
    'ROLE_SERVICE_MANAGER',
];

export const COMPANY_MANAGEMENT_ROLES: Role[] = [
    'ROLE_ADMIN',
    'ROLE_SERVICE_MANAGER',
];

export const UNIT_MANAGEMENT_ROLES: Role[] = [
    'ROLE_ADMIN',
    'ROLE_SERVICE_COORDINATOR',
];

export const SERVICE_REQUEST_CREATION_ROLES: Role[] = [
    'ROLE_COMPANY_CONTACT_PERSON',
];

export const SERVICE_REQUEST_PROCESSING_ROLES: Role[] = [
    'ROLE_ADMIN',
    'ROLE_SERVICE_COORDINATOR',
];

export const REFERENCE_DATA_MANAGEMENT_ROLES: Role[] = ['ROLE_ADMIN'];

export const ADMIN_MANAGEMENT_ROLES: Role[] = ['ROLE_ADMIN'];

export type UserName = Partial<
    Pick<UserDto, 'firstName' | 'lastName' | 'middleName'>
>;
