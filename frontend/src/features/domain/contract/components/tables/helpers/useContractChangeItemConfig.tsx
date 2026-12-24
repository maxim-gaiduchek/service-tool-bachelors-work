import { Typography } from 'antd';

import { isArrayOf, isIdDto } from 'features/common';
import dayjs from 'features/dates';
import { isJsonPrimitive } from 'features/json';

import { CompanyLink, useCompaniesQuery } from 'features/domain/company';
import {
    ContractDto,
    isUnitOwnershipType,
    UnitOwnershipTypeBadge,
} from 'features/domain/contract';
import { HistoryTableProps } from 'features/domain/history';
import { isHistoryUnitBaseInfoDto, UnitsLinksCol } from 'features/domain/unit';

export const useContractChangeItemConfig =
    (): HistoryTableProps<ContractDto>['changeItemConfigs'] => {
        const { data: companiesPage } = useCompaniesQuery({
            deleted: null,
            pageSize: 0,
        });

        return [
            {
                fieldName: 'company',
                renderValue: (value, old) => {
                    if (!isIdDto(value)) {
                        return (
                            <Typography.Text
                                type={old ? 'secondary' : undefined}
                            >
                                -
                            </Typography.Text>
                        );
                    }
                    const company = companiesPage?.companies.find(
                        (m) => m.id === value.id,
                    );
                    if (!company) {
                        return (
                            <Typography.Text
                                type={old ? 'secondary' : undefined}
                            >
                                -
                            </Typography.Text>
                        );
                    }
                    return (
                        <CompanyLink
                            company={company}
                            type={old ? 'secondary' : undefined}
                        />
                    );
                },
            },
            {
                fieldName: 'ownershipType',
                renderValue: (value, old) => {
                    if (!value || !isJsonPrimitive(value)) {
                        return (
                            <Typography.Text
                                type={old ? 'secondary' : undefined}
                            >
                                -
                            </Typography.Text>
                        );
                    }
                    if (!isUnitOwnershipType(value)) {
                        return String(value);
                    }
                    return <UnitOwnershipTypeBadge ownershipType={value} />;
                },
            },
            {
                fieldName: 'contractStartDate',
                renderValue: (value, old) => {
                    if (
                        !value ||
                        typeof value !== 'string' ||
                        !dayjs(value, 'YYYY-MM-DD').isValid()
                    ) {
                        return (
                            <Typography.Text
                                type={old ? 'secondary' : undefined}
                            >
                                -
                            </Typography.Text>
                        );
                    }
                    return (
                        <Typography.Text type={old ? 'secondary' : undefined}>
                            {dayjs(value, 'YYYY-MM-DD').format('L')}
                        </Typography.Text>
                    );
                },
            },
            {
                fieldName: 'contractEndDate',
                renderValue: (value, old) => {
                    if (
                        !value ||
                        typeof value !== 'string' ||
                        !dayjs(value, 'YYYY-MM-DD').isValid()
                    ) {
                        return (
                            <Typography.Text
                                type={old ? 'secondary' : undefined}
                            >
                                -
                            </Typography.Text>
                        );
                    }
                    return (
                        <Typography.Text type={old ? 'secondary' : undefined}>
                            {dayjs(value, 'YYYY-MM-DD').format('L')}
                        </Typography.Text>
                    );
                },
            },
            {
                fieldName: 'units',
                renderValue: (value, old) => {
                    if (
                        !isArrayOf(value, isHistoryUnitBaseInfoDto) ||
                        value.length === 0
                    ) {
                        return (
                            <Typography.Text
                                type={old ? 'secondary' : undefined}
                            >
                                -
                            </Typography.Text>
                        );
                    }
                    return (
                        <UnitsLinksCol
                            units={value}
                            type={old ? 'secondary' : undefined}
                        />
                    );
                },
            },
        ];
    };
