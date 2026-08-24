import dayjs from 'dayjs';
import { Role, ROLES, UserDto, UserName } from 'features/domain/user';
import { Lang } from 'features/lang';

const NAME_ORDER: Record<
    Lang,
    Array<Extract<keyof UserDto, 'firstName' | 'lastName' | 'middleName'>>
> = {
    EN: ['firstName', 'middleName', 'lastName'],
    UA: ['lastName', 'firstName', 'middleName'],
    CZ: ['firstName', 'middleName', 'lastName'],
};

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
