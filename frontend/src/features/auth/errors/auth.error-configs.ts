import { ErrorConfig } from 'features/errors';

export const authErrorConfigs: ErrorConfig[] = [
    {
        codes: ['SEC-AUTH-001', 'SEC-AUTH-002', 'SEC-AUTH-003', 'SEC-AUTH-005'],
        notify: false,
    },
];
