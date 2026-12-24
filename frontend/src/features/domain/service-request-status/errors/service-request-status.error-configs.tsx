import React from 'react';

import {
    alreadyExistsErrorFields,
    ErrorConfig,
    errorIdValues,
    errorTranslatedNameComponents,
    errorTranslatedNameValues,
    renderErrorParam,
    toNamedParam,
} from 'features/errors';

import {
    ServiceRequestStatusBadge,
    ServiceRequestStatusErrorParamDto,
} from 'features/domain/service-request-status';

export const serviceRequestStatusErrorConfigs: ErrorConfig[] = [
    {
        codes: 'ROOT-SRS-001',
        values: errorIdValues,
    },
    {
        codes: 'ROOT-SRS-002',
        values: errorTranslatedNameValues,
        components: errorTranslatedNameComponents,
        fields: alreadyExistsErrorFields(({ value }) => [
            'names',
            value(1) ?? 'EN',
        ]),
    },
    {
        codes: 'ROOT-SRS-003',
        components: () => ({
            pendingGroup: <ServiceRequestStatusBadge statusGroup="PENDING" />,
        }),
    },
    {
        codes: 'ROOT-SRS-006',
        components: ({ param }) => ({
            status: renderErrorParam(
                toNamedParam(param<ServiceRequestStatusErrorParamDto>(0)),
                (status) => <ServiceRequestStatusBadge status={status} />,
            ),
        }),
    },
];
