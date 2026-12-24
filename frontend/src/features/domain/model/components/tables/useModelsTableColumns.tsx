import { TableProps } from 'antd';

import { useTableColumns } from 'components/tables';

import { ManufacturerBadge } from 'features/domain/manufacturer';
import {
    ModelBadge,
    ModelDto,
    ModelTableColumnsActionButtons,
} from 'features/domain/model';

export const useModelsTableColumns = (): TableProps<ModelDto>['columns'] =>
    useTableColumns<ModelDto>({
        ns: 'model:table',
        columns: [
            {
                key: 'name',
                dataIndex: 'name',
                width: 300,
                sorter: (a, b) => a.name.localeCompare(b.name),
                defaultSortOrder: 'ascend',
                render: (_, model) => <ModelBadge model={model} />,
            },
            {
                key: 'manufacturer',
                dataIndex: 'manufacturer',
                width: 300,
                sorter: (a, b) =>
                    a.manufacturer.name.localeCompare(b.manufacturer.name),
                render: (_, { manufacturer }) => (
                    <ManufacturerBadge manufacturer={manufacturer} />
                ),
            },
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
                render: (model) => (
                    <ModelTableColumnsActionButtons model={model} />
                ),
            },
        ],
    });
