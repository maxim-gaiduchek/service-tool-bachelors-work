import { TableProps } from 'antd';
import {
    ManufacturerDto,
    ManufacturerTableColumnsActionButtons,
} from 'features/domain/manufacturer';
import { UnitType } from 'features/domain/unit';
import { useTranslation } from 'react-i18next';

import { useTableColumns } from 'components/tables';
import { DeletedStatus } from 'components/text';

interface UseManufacturersTableColumnsHook {
    showUnitType?: boolean;
}

export const useManufacturersTableColumns = ({
    showUnitType = false,
}: UseManufacturersTableColumnsHook = {}): TableProps<ManufacturerDto>['columns'] => {
    const { t } = useTranslation('unit');
    return useTableColumns<ManufacturerDto>({
        ns: 'manufacturer:table',
        columns: [
            {
                key: 'name',
                dataIndex: 'name',
                width: 300,
                sorter: (a, b) => a.name.localeCompare(b.name),
                defaultSortOrder: 'ascend',
                render: (name, { deleted }) => (
                    <DeletedStatus deleted={deleted}>{name}</DeletedStatus>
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
                dataIndex: 'description',
            },
            {
                key: 'actions',
                title: false,
                width: 150,
                align: 'center',
                fixed: 'end',
                render: (manufacturer) => (
                    <ManufacturerTableColumnsActionButtons
                        manufacturer={manufacturer}
                    />
                ),
            },
        ],
    });
};
