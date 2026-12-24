import React from 'react';

import { ErrorConfig } from 'features/errors';

import { Role, RoleBadge } from 'features/domain/user';

export const workerErrorConfigs: ErrorConfig[] = [
    {
        codes: 'ROOT-WORK-001',
        values: ({ value }) => ({ id: value(0) }),
    },
    {
        codes: 'ROOT-WORK-002',
        components: ({ value }) => {
            const role = value(0);
            return {
                role: role ? <RoleBadge role={role as Role} /> : <span />,
            };
        },
    },
];
