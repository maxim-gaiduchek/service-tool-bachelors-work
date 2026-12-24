import {
    alreadyExistsErrorFields,
    ErrorConfig,
    errorIdValues,
    errorNameValues,
} from 'features/errors';

export const regionErrorConfigs: ErrorConfig[] = [
    {
        codes: 'ROOT-REG-001',
        values: errorIdValues,
    },
    {
        codes: 'ROOT-REG-002',
        values: errorNameValues,
        fields: alreadyExistsErrorFields('name'),
    },
];
