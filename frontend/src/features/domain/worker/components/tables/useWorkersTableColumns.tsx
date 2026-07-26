import { RegionDto, RegionsLinksCol } from 'features/domain/region';
import { RolesCol, UserBadge } from 'features/domain/user';
import {
    WorkerDto,
    WorkerTableColumnsActionButtons,
} from 'features/domain/worker';

import { useTableColumns, UseTableColumnsParams } from 'components/tables';

export const useWorkersTableColumns = (
    params: Pick<UseTableColumnsParams<WorkerDto>, 'sortBy' | 'sortDirection'>,
) =>
    useTableColumns<WorkerDto>({
        ns: 'worker.table',
        columns: [
            {
                key: 'fullName',
                fixed: 'start',
                width: 300,
                render: (worker) => (
                    <UserBadge user={worker} showAvatar={false} />
                ),
                sortKey: 'fullName',
            },
            {
                key: 'email',
                dataIndex: 'email',
                sortKey: 'email',
            },
            {
                key: 'phone',
                dataIndex: 'phone',
                sortKey: 'phone',
            },
            {
                key: 'regions',
                dataIndex: 'regions',
                render: (regions: RegionDto[]) => (
                    <RegionsLinksCol regions={regions} />
                ),
                sortKey: 'regions',
            },
            {
                key: 'roles',
                dataIndex: 'roles',
                render: (roles) => <RolesCol roles={roles} />,
                sortKey: 'role',
            },
            {
                key: 'actions',
                title: false,
                align: 'center',
                fixed: 'end',
                render: (worker) => (
                    <WorkerTableColumnsActionButtons worker={worker} />
                ),
            },
        ],
        ...params,
    });
