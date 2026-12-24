import { TableProps } from 'antd';
import {
    EquipmentTypeDto,
    equipmentTypesComparator,
    EquipmentTypeTableColumnsActionButtons,
} from 'features/domain/equipment-type';
import { UnitType } from 'features/domain/unit';
import { fetchTranslationOrFallback, useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { useTableColumns } from 'components/tables';
import { DeletedStatus } from 'components/text';

interface UseEquipmentTypesTableColumnsHook {
    showUnitType?: boolean;
}

export const useEquipmentTypesTableColumns = ({
    showUnitType = false,
}: UseEquipmentTypesTableColumnsHook = {}): TableProps<EquipmentTypeDto>['columns'] => {
    const { lang } = useLanguageConfig();
    const { t } = useTranslation('unit');
    return useTableColumns<EquipmentTypeDto>({
        ns: 'equipmentType:table',
        columns: [
            {
                key: 'name',
                dataIndex: 'names',
                width: 300,
                sorter: (a, b) => equipmentTypesComparator(a, b, lang),
                defaultSortOrder: 'ascend',
                render: (names, { deleted }) => (
                    <DeletedStatus deleted={deleted}>
                        {fetchTranslationOrFallback(names, lang)}
                    </DeletedStatus>
                ),
            },
            ...(showUnitType
                ? [
                      {
                          key: 'unitType',
                          dataIndex: 'unitType',
                          width: 300,
                          render: (unitType: UnitType) =>
                              t(`unitType.${unitType}`),
                      },
                  ]
                : []),
            {
                key: 'description',
                dataIndex: 'descriptions',
                render: (descriptions) =>
                    fetchTranslationOrFallback(descriptions, lang),
            },
            {
                key: 'actions',
                title: false,
                width: 150,
                align: 'center',
                fixed: 'end',
                render: (equipmentType) => (
                    <EquipmentTypeTableColumnsActionButtons
                        equipmentType={equipmentType}
                    />
                ),
            },
        ],
    });
};
