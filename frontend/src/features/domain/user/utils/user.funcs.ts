import { PATHS } from 'app/router/paths';

import dayjs from 'features/dates';
import { Lang } from 'features/lang';

import {
    ADMIN_MANAGEMENT_ROLES,
    Role,
    ROLES,
    USER_MANAGEMENT_ROLES,
    UserDto,
    UserName,
    WORKER_ROLES,
} from 'features/domain/user';

const NAME_ORDER: Record<
    Lang,
    Extract<keyof UserDto, 'firstName' | 'lastName' | 'middleName'>[]
> = {
    EN: ['firstName', 'middleName', 'lastName'],
    UA: ['lastName', 'firstName', 'middleName'],
    CZ: ['firstName', 'middleName', 'lastName'],
};

export const buildUserFullName = ({
    firstName,
    lastName,
    middleName,
}: UserName): string =>
    [firstName, lastName, middleName]
        .map((part) => part?.trim())
        .filter(Boolean)
        .join(' ');

export const rolesComparator = (a: Role, b: Role): number =>
    ROLES.indexOf(a) - ROLES.indexOf(b);

export const buildUserName = (
    user: UserName | undefined,
    lang: Lang = 'UA',
    withMiddleName = true,
): string => {
    const order = withMiddleName
        ? NAME_ORDER[lang]
        : NAME_ORDER[lang].filter((key) => key !== 'middleName');
    return order
        .map((key) => user?.[key])
        .filter(Boolean)
        .join(' ');
};

export const compareDates = (a: string | undefined, b: string | undefined) => {
    if (!a && !b) {
        return 0;
    }
    if (!a) {
        return 1;
    }
    if (!b) {
        return -1;
    }
    const aCreatedAt = dayjs(a).valueOf();
    const bCreatedAt = dayjs(b).valueOf();
    return aCreatedAt - bCreatedAt;
};

export const compareUsers = (
    a: UserDto | undefined,
    b: UserDto | undefined,
) => {
    if (!a && !b) {
        return 0;
    }
    if (!a) {
        return 1;
    }
    if (!b) {
        return -1;
    }
    const firstNameComp = a.firstName.localeCompare(b.firstName);
    if (firstNameComp !== 0) {
        return firstNameComp;
    }
    const lastNameComp = a.lastName.localeCompare(b.lastName);
    if (lastNameComp !== 0) {
        return lastNameComp;
    }
    return a.middleName?.localeCompare(b.middleName ?? '') ?? 0;
};

export const buildUserProfilePath = (userId: number, roles: Role[] = []) => {
    if (roles.includes('ROLE_COMPANY_CONTACT_PERSON')) {
        return PATHS.COMPANIES.CONTACT_PEOPLE.DETAIL(userId);
    }
    if (roles.some((role) => WORKER_ROLES.includes(role))) {
        return PATHS.SERVICE.WORKERS.DETAIL(userId);
    }
    return PATHS.USERS.DETAIL(userId);
};

export const isUserDto = (value: unknown): value is UserDto =>
    typeof value === 'object' &&
    value !== null &&
    'id' in value &&
    'firstName' in value &&
    'lastName' in value;

export const getWorkerManagementRoles = (workerRoles: Role[]): Role[] =>
    workerRoles.includes('ROLE_ADMIN')
        ? ADMIN_MANAGEMENT_ROLES
        : USER_MANAGEMENT_ROLES;
