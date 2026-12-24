import React from 'react';

import {
    alreadyExistsErrorFields,
    ErrorConfig,
    errorIdValues,
    errorNameValues,
    renderErrorParam,
} from 'features/errors';

import { UnitType, UnitTypeBadge } from 'features/domain/unit';

export const manufacturerErrorConfigs: ErrorConfig[] = [
    {
        codes: 'ROOT-MNFC-001',
        values: errorIdValues,
    },
    {
        codes: 'ROOT-MNFC-002',
        values: errorNameValues,
        components: ({ value }) => ({
            unitType: renderErrorParam(
                value(1) as UnitType | undefined,
                (unitType) => <UnitTypeBadge unitType={unitType} />,
            ),
        }),
        fields: alreadyExistsErrorFields('name'),
    },
];
