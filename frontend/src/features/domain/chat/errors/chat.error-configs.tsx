import React from 'react';

import {
    ErrorConfig,
    errorIdValues,
    renderErrorParam,
    translateError,
} from 'features/errors';

import { ServiceRequestLink } from 'features/domain/service-request';

export const chatErrorConfigs: ErrorConfig[] = [
    {
        codes: [
            'CHAT-CHAT-001',
            'CHAT-CHM-001',
            'CHAT-CHM-002',
            'CHAT-CHM-003',
        ],
        values: errorIdValues,
    },
    {
        codes: ['CHAT-CHAT-002', 'CHAT-CHAT-003'],
        components: ({ value }) => ({
            request: renderErrorParam(value(0), (requestId) => (
                <ServiceRequestLink requestId={Number(requestId)} />
            )),
        }),
    },
    {
        codes: ['CHAT-CHAT-006', 'CHAT-CHAT-007', 'CHAT-CHAT-010'],
        values: ({ value }) => ({
            type: translateError(`chats:type.${value(0)}.name`),
        }),
    },
];
