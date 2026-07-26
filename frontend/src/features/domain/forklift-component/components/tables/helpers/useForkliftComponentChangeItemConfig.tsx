import { isIdDto } from 'features/common';
import { DeletedStatus } from 'components/text';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';
import React from 'react';
import { useManufacturersQuery } from 'features/domain/manufacturer';
import { useEquipmentTypesQuery } from 'features/domain/equipment-type';
import { HistoryTableProps } from 'features/domain/history';
import { ForkliftComponentDto } from 'features/domain/forklift-component';

export const useForkliftComponentChangeItemConfig =
    (): HistoryTableProps<ForkliftComponentDto>['changeItemConfigs'] => {
        const { lang } = useLanguageConfig();

        const { data: manufacturers } = useManufacturersQuery({
            deleted: null,
        });
        const { data: equipmentTypes } = useEquipmentTypesQuery({
            deleted: null,
        });

        return [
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
        ];
    };
