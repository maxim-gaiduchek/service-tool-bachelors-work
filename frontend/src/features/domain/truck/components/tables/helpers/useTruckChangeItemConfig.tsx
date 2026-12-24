import React from 'react';

import { Typography } from 'antd';

import { DeletedStatus } from 'components/text';

import { isArrayOf, isIdDto, isNumber } from 'features/common';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';

import { ContractLink, isContractDto } from 'features/domain/contract';
import { useEquipmentTypesQuery } from 'features/domain/equipment-type';
import {
    HistoryTableProps,
    isHistoryNamedEntity,
} from 'features/domain/history';
import { LocationLink } from 'features/domain/location';
import { useManufacturersQuery } from 'features/domain/manufacturer';
import { HistoryModelValue } from 'features/domain/model';
import { TruckDto } from 'features/domain/truck';
import { isHistoryUnitBaseInfoDto, UnitsLinksCol } from 'features/domain/unit';

export const useTruckChangeItemConfig =
    (): HistoryTableProps<TruckDto>['changeItemConfigs'] => {
        const { lang } = useLanguageConfig();

        const { data: manufacturers } = useManufacturersQuery({
            deleted: null,
        });
        const { data: equipmentTypes } = useEquipmentTypesQuery({
            deleted: null,
        });

        return [
            {
                fieldName: 'model',
                renderValue: (value, old) => (
                    <HistoryModelValue value={value} old={old} />
                ),
            },
            {
                fieldName: 'operatingHours',
                renderValue: (value, old) => {
                    if (!isNumber(value)) {
                        return '-';
                    }
                    return (
                        <Typography.Text type={old ? 'secondary' : undefined}>
                            {value}
                        </Typography.Text>
                    );
                },
            },
            {
                fieldName: 'manufacturer',
                renderValue: (value, old) => {
                    if (!isIdDto(value)) {
                        return '-';
                    }
                    const manufacturer = manufacturers?.find(
                        (m) => m.id === value.id,
                    );
                    if (!manufacturer) {
                        return '-';
                    }
                    return (
                        <DeletedStatus
                            deleted={manufacturer.deleted ?? false}
                            type={old ? 'secondary' : undefined}
                        >
                            {manufacturer.name}
                        </DeletedStatus>
                    );
                },
            },
            {
                fieldName: 'equipmentType',
                renderValue: (value, old) => {
                    if (!isIdDto(value)) {
                        return '-';
                    }
                    const equipmentType = equipmentTypes?.find(
                        (m) => m.id === value.id,
                    );
                    if (!equipmentType) {
                        return '-';
                    }
                    return (
                        <DeletedStatus
                            deleted={equipmentType.deleted ?? false}
                            type={old ? 'secondary' : undefined}
                        >
                            {fetchTranslationOrFallback(
                                equipmentType.names,
                                lang,
                            )}
                        </DeletedStatus>
                    );
                },
            },
            {
                fieldName: 'location',
                renderValue: (value, old) => {
                    if (!isHistoryNamedEntity(value)) {
                        return '-';
                    }
                    return (
                        <LocationLink
                            location={value}
                            type={old ? 'secondary' : undefined}
                        /> // can be deprecated deleted info
                    );
                },
            },
            {
                fieldName: 'contract',
                renderValue: (value, old) => {
                    if (!isContractDto(value)) {
                        return '-';
                    }
                    return (
                        <ContractLink
                            contract={value}
                            type={old ? 'secondary' : undefined}
                        />
                    );
                },
            },
            {
                fieldName: 'attachments',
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
