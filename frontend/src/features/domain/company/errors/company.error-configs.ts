import {
    alreadyExistsErrorFields,
    ErrorConfig,
    errorIdValues,
    errorNameValues,
} from 'features/errors';

export const companyErrorConfigs: ErrorConfig[] = [
    {
        codes: 'ROOT-COM-001',
        values: errorIdValues,
    },
    {
        codes: 'ROOT-COM-002',
        values: errorNameValues,
        fields: alreadyExistsErrorFields('name'),
    },
    {
        codes: 'ROOT-COM-003',
        fields: alreadyExistsErrorFields('registrationNumber'),
    },
];
