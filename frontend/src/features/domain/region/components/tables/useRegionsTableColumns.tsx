import { TableProps } from 'antd';

import { useTableColumns } from 'components/tables';

import {
    RegionDto,
    RegionLink,
    RegionTableColumnsActionButtons,
} from 'features/domain/region';
import { REFERENCE_DATA_MANAGEMENT_ROLES } from 'features/domain/user';

export const useRegionsTableColumns = (): TableProps<RegionDto>['columns'] =>
    useTableColumns<RegionDto>({
        ns: 'region:table',
        columns: [
            {
                key: 'name',
                dataIndex: 'name',
                fixed: 'start',
                width: 300,
                sorter: (a, b) => a.name.localeCompare(b.name),
                defaultSortOrder: 'ascend',
                render: (_, region) => <RegionLink region={region} />,
            },
            {
                key: 'description',
                dataIndex: 'description',
                width: '70%',
            },
            {
                key: 'actions',
                roles: REFERENCE_DATA_MANAGEMENT_ROLES,
                title: false,
                align: 'center',
                fixed: 'end',
                render: (region) => (
                    <RegionTableColumnsActionButtons region={region} />
                ),
            },
        ],
    });
