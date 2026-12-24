import React from 'react';

import {
    alreadyExistsErrorFields,
    ErrorConfig,
    ErrorContext,
    errorIdValues,
    formatErrorDate,
    renderErrorParam,
    translateError,
} from 'features/errors';

import { ContractErrorParamDto, ContractLink } from 'features/domain/contract';
import { UnitErrorParamBadge, UnitErrorParamDto } from 'features/domain/unit';

const renderContract = (param?: ContractErrorParamDto) =>
    renderErrorParam(param, (contract) => <ContractLink contract={contract} />);

const contractDatesValues = ({ value }: ErrorContext) => ({
    endDate: formatErrorDate(value(0)),
    startDate: formatErrorDate(value(1)),
});

export const contractErrorConfigs: ErrorConfig[] = [
    {
        codes: 'ROOT-CNTR-001',
        values: errorIdValues,
    },
    {
        codes: 'ROOT-CNTR-002',
        values: contractDatesValues,
        fields: (context) => [
            {
                name: 'contractEndDate',
                errors: [
                    translateError(
                        'ROOT-CNTR-002',
                        contractDatesValues(context),
                    ),
                ],
            },
        ],
    },
    {
        codes: 'ROOT-CNTR-003',
        values: ({ value }) => ({ date: formatErrorDate(value(1)) }),
        components: ({ param }) => ({
            contract: renderContract(param<ContractErrorParamDto>(0)),
        }),
    },
    {
        codes: 'ROOT-CNTR-004',
        components: ({ param }) => ({
            unit: <UnitErrorParamBadge unit={param<UnitErrorParamDto>(0)} />,
            contract: renderContract(param<ContractErrorParamDto>(1)),
        }),
    },
    {
        codes: 'ROOT-CNTR-007',
        components: ({ param }) => ({
            unit: <UnitErrorParamBadge unit={param<UnitErrorParamDto>(0)} />,
            contract: renderContract(param<ContractErrorParamDto>(1)),
        }),
    },
    {
        codes: 'ROOT-CNTR-005',
        components: ({ param }) => ({
            unit: <UnitErrorParamBadge unit={param<UnitErrorParamDto>(0)} />,
        }),
    },
    {
        codes: 'ROOT-CNTR-006',
        fields: alreadyExistsErrorFields('contractNumber'),
    },
];
