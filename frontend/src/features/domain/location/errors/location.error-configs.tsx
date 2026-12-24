import React from 'react';

import {
    alreadyExistsErrorFields,
    ErrorConfig,
    errorIdValues,
    errorNameValues,
    NamedBaseEntityErrorParamDto,
    renderErrorParam,
} from 'features/errors';

import { CompanyLink } from 'features/domain/company';
import { LocationErrorParamDto, LocationLink } from 'features/domain/location';
import { RegionLink } from 'features/domain/region';

const renderCompany = (param?: NamedBaseEntityErrorParamDto) =>
    renderErrorParam(param, ({ id, name, deleted }) => (
        <CompanyLink company={{ id, name: name ?? `#${id}`, deleted }} />
    ));

export const locationErrorConfigs: ErrorConfig[] = [
    {
        codes: 'ROOT-LOC-001',
        values: errorIdValues,
    },
    {
        codes: 'ROOT-LOC-002',
        values: errorNameValues,
        components: ({ param }) => ({
            region: renderErrorParam(
                param<NamedBaseEntityErrorParamDto>(1),
                ({ id, name, deleted }) => (
                    <RegionLink
                        region={{ id, name: name ?? `#${id}`, deleted }}
                    />
                ),
            ),
            company: renderCompany(param<NamedBaseEntityErrorParamDto>(2)),
        }),
        fields: alreadyExistsErrorFields('name'),
    },
    {
        codes: 'ROOT-LOC-003',
        components: ({ param }) => ({
            location: renderErrorParam(
                param<LocationErrorParamDto>(0),
                ({ id, name, deleted }) => (
                    <LocationLink
                        location={{ id, name: name ?? `#${id}`, deleted }}
                    />
                ),
            ),
            company: renderCompany(param<NamedBaseEntityErrorParamDto>(1)),
        }),
    },
];
