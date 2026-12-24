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
    ServiceRequestTypeBadge,
    ServiceRequestTypeErrorParamDto,
} from 'features/domain/service-request-type';

export const serviceRequestTypeErrorConfigs: ErrorConfig[] = [
    {
        codes: 'ROOT-SRT-001',
        values: errorIdValues,
    },
    {
        codes: 'ROOT-SRT-002',
        values: errorTranslatedNameValues,
        components: errorTranslatedNameComponents,
        fields: alreadyExistsErrorFields(({ value }) => [
            'names',
            value(1) ?? 'EN',
        ]),
    },
    {
        codes: 'ROOT-SRT-004',
        components: ({ param }) => ({
            type: renderErrorParam(
                toNamedParam(param<ServiceRequestTypeErrorParamDto>(0)),
                (type) => <ServiceRequestTypeBadge type={type} />,
            ),
        }),
    },
];
