import { useTableColumns, UseTableColumnsParams } from 'components/tables';

import { RegionDto, RegionsLinksCol } from 'features/domain/region';
import {
    RolesCol,
    USER_MANAGEMENT_ROLES,
    UserBadge,
} from 'features/domain/user';
import {
    WorkerDto,
    WorkerTableColumnsActionButtons,
} from 'features/domain/worker';

interface UseWorkersTableColumnsParams extends Pick<
    UseTableColumnsParams<WorkerDto>,
    'sortBy' | 'sortDirection'
> {
    showActions?: boolean;
}

export const useWorkersTableColumns = ({
    showActions = true,
    ...params
}: UseWorkersTableColumnsParams) =>
    useTableColumns<WorkerDto>({
        ns: 'worker:table',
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
                sortKey: 'region',
            },
            {
                key: 'roles',
                dataIndex: 'roles',
                render: (roles) => <RolesCol roles={roles} />,
                sortKey: 'role',
            },
            ...(showActions
                ? [
                      {
                          key: 'actions',
                          roles: USER_MANAGEMENT_ROLES,
                          title: false as const,
                          align: 'center' as const,
                          fixed: 'end' as const,
                          render: (worker: WorkerDto) => (
                              <WorkerTableColumnsActionButtons
                                  worker={worker}
                              />
                          ),
                      },
                  ]
                : []),
        ],
        ...params,
    });
