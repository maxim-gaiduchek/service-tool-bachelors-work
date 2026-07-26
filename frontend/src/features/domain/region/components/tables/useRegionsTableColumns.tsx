import { TableProps } from 'antd';
import {
    RegionDto,
    RegionLink,
    RegionTableColumnsActionButtons,
} from 'features/domain/region';

import { useTableColumns } from 'components/tables';

export const useRegionsTableColumns = (): TableProps<RegionDto>['columns'] => {
    return useTableColumns<RegionDto>({
        ns: 'region.table',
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
                title: false,
                align: 'center',
                fixed: 'end',
                render: (region) => (
                    <RegionTableColumnsActionButtons region={region} />
                ),
            },
        ],
    });
};
