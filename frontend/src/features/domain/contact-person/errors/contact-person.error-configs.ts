import { ErrorConfig } from 'features/errors';

export const contactPersonErrorConfigs: ErrorConfig[] = [
    {
        codes: 'ROOT-CTPS-001',
        values: ({ value }) => ({ id: value(0) }),
    },
];
