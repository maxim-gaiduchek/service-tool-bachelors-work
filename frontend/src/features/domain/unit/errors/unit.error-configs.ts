import {
    alreadyExistsErrorFields,
    ErrorConfig,
    errorIdValues,
} from 'features/errors';

export const unitErrorConfigs: ErrorConfig[] = [
    {
        codes: ['ROOT-UNIT-001', 'ROOT-UNDC-001'],
        values: errorIdValues,
    },
    {
        codes: 'ROOT-UNIT-002',
        values: ({ value }) => ({ serialNumber: value(0) }),
        fields: alreadyExistsErrorFields('serialNumber'),
    },
];
