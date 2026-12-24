import React from 'react';

import { ErrorConfig, errorIdValues } from 'features/errors';

import { UnitErrorParamBadge, UnitErrorParamDto } from 'features/domain/unit';

export const truckErrorConfigs: ErrorConfig[] = [
    {
        codes: 'ROOT-TRCK-001',
        values: errorIdValues,
    },
    {
        codes: 'ROOT-TRCK-002',
        components: ({ param }) => ({
            attachment: (
                <UnitErrorParamBadge
                    unit={param<UnitErrorParamDto>(0)}
                    unitType="ATTACHMENT"
                />
            ),
            truck: (
                <UnitErrorParamBadge
                    unit={param<UnitErrorParamDto>(1)}
                    unitType="TRUCK"
                />
            ),
        }),
    },
];
