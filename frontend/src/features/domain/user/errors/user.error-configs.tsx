import React from 'react';

import {
    ErrorConfig,
    errorIdValues,
    renderErrorParam,
    translateError,
} from 'features/errors';

import {
    Role,
    RoleBadge,
    UserBadge,
    UserErrorParamDto,
} from 'features/domain/user';

const renderRole = (role?: string) =>
    renderErrorParam(role as Role | undefined, (value) => (
        <RoleBadge role={value} />
    ));

export const userErrorConfigs: ErrorConfig[] = [
    {
        codes: ['ROOT-USER-001', 'SEC-USAU-001'],
        values: errorIdValues,
    },
    {
        codes: 'ROOT-USER-002',
        values: errorIdValues,
        components: ({ value }) => ({
            role: renderRole(value(1)),
        }),
    },
    {
        codes: 'ROOT-USER-003',
        components: ({ param, value }) => ({
            user: renderErrorParam(param<UserErrorParamDto>(0), (user) => (
                <UserBadge user={user} showAvatar={false} />
            )),
            role: renderRole(value(1)),
        }),
    },
    {
        codes: 'ROOT-USER-005',
        components: ({ param }) => ({
            user: renderErrorParam(param<UserErrorParamDto>(0), (user) => (
                <UserBadge user={user} showAvatar={false} />
            )),
        }),
    },
    {
        codes: 'SEC-USAU-003',
        fields: () => [
            {
                name: ['credentials', 'login'],
                errors: [translateError('SEC-USAU-003')],
            },
        ],
    },
    {
        codes: 'SEC-USAU-004',
        fields: () => [
            {
                name: 'email',
                errors: [translateError('SEC-USAU-004')],
            },
        ],
    },
    {
        codes: 'SEC-USAU-005',
        values: ({ value }) => ({ login: value(0) }),
    },
    {
        codes: 'SEC-USAU-006',
        values: ({ value }) => ({ email: value(0) }),
    },
];
