import React from 'react';

import { ErrorConfig, errorIdValues, renderErrorParam } from 'features/errors';

import { Role, RoleBadge } from 'features/domain/user';

export const customFieldErrorConfigs: ErrorConfig[] = [
    {
        codes: ['ROOT-CSTF-001', 'ROOT-CSTF-002'],
        values: errorIdValues,
    },
    {
        codes: 'ROOT-CSTF-003',
        components: ({ value }) => ({
            role: renderErrorParam(value(0) as Role | undefined, (role) => (
                <RoleBadge role={role} />
            )),
        }),
    },
];
