import { DeletedStatus } from 'components/text';

import { isIdDto } from 'features/common';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';

import { AttachmentDto } from 'features/domain/attachment';
import { ContractLink, isContractDto } from 'features/domain/contract';
import { useEquipmentTypesQuery } from 'features/domain/equipment-type';
import {
    HistoryTableProps,
    isHistoryNamedEntity,
} from 'features/domain/history';
import { LocationLink } from 'features/domain/location';
import { useManufacturersQuery } from 'features/domain/manufacturer';
import { HistoryModelValue } from 'features/domain/model';
import { TruckLink } from 'features/domain/truck';
import { isHistoryUnitBaseInfoDto } from 'features/domain/unit';

export const useAttachmentChangeItemConfig =
    (): HistoryTableProps<AttachmentDto>['changeItemConfigs'] => {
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
                fieldName: 'truck',
                renderValue: (value, old) => {
                    if (!isHistoryUnitBaseInfoDto(value)) {
                        return '-';
                    }
                    return (
                        <TruckLink
                            truck={value}
                            type={old ? 'secondary' : undefined}
                        />
                    );
                },
            },
        ];
    };
