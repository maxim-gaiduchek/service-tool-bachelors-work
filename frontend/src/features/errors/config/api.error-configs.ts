import { type ErrorConfig } from './error-config.types';

export const apiErrorConfigs: ErrorConfig[] = [
    {
        codes: ['API-VLD-003', 'API-VLD-004'],
        values: ({ value }) => ({ name: value(0) }),
    },
    {
        codes: 'API-REQ-001',
        values: ({ value }) => ({ method: value(0) }),
    },
    {
        codes: 'API-REQ-002',
        values: ({ value }) => ({ contentType: value(0) }),
    },
    {
        codes: 'API-REQ-006',
        values: ({ value }) => ({ max: value(0) }),
    },
];
