import {
    alreadyExistsErrorFields,
    ErrorConfig,
    errorIdValues,
    errorTranslatedNameComponents,
    errorTranslatedNameValues,
} from 'features/errors';

export const equipmentTypeErrorConfigs: ErrorConfig[] = [
    {
        codes: 'ROOT-EQTP-001',
        values: errorIdValues,
    },
    {
        codes: 'ROOT-EQTP-002',
        values: errorTranslatedNameValues,
        components: errorTranslatedNameComponents,
        fields: alreadyExistsErrorFields(({ value }) => [
            'names',
            value(1) ?? 'EN',
        ]),
    },
];
