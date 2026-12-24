import { TableProps } from 'antd';

import {
    ColumnConfig,
    useTableColumns,
    UseTableColumnsParams,
} from 'components/tables';

import { CompanyLink } from 'features/domain/company';
import {
    LocationDto,
    LocationLink,
    LocationTableColumnsActionButtons,
} from 'features/domain/location';
import { RegionLink } from 'features/domain/region';
import { REFERENCE_DATA_MANAGEMENT_ROLES } from 'features/domain/user';

interface UseLocationsTableColumnsHook extends Pick<
    UseTableColumnsParams<LocationDto>,
    'sortBy' | 'sortDirection'
> {
    showActions?: boolean;
    showRegionSort?: boolean;
}

export const useLocationsTableColumns = ({
    showActions = true,
    showRegionSort = true,
    ...params
}: UseLocationsTableColumnsHook = {}): TableProps<LocationDto>['columns'] => {
    const ns = 'location:table';

    const actionsColumn: ColumnConfig<LocationDto> = {
        key: 'actions',
        roles: REFERENCE_DATA_MANAGEMENT_ROLES,
        title: false,
        align: 'center',
        fixed: 'end',
        render: (location) => (
            <LocationTableColumnsActionButtons location={location} />
        ),
    };

    return useTableColumns<LocationDto>({
        ns,
        columns: [
            {
                key: 'name',
                fixed: 'start',
                render: (_, location) => <LocationLink location={location} />,
                sortKey: 'name',
            },
            {
                key: 'region',
                dataIndex: 'region',
                render: (region) => <RegionLink region={region} />,
                sorter: showRegionSort,
                sortKey: 'region',
            },
            {
                key: 'company',
                dataIndex: 'company',
                render: (company) =>
                    company && <CompanyLink company={company} />,
                sortKey: 'company',
            },
            {
                key: 'address',
                dataIndex: 'address',
                sortKey: 'address',
            },
            {
                key: 'description',
                dataIndex: 'description',
                width: 300,
            },
            ...(showActions ? [actionsColumn] : []),
        ],
        ...params,
    });
};
