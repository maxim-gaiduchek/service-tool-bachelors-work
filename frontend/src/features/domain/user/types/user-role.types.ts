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
