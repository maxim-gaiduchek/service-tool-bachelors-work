import { TableProps } from 'antd';
import { PATHS } from 'app/router';

import {
    ColumnConfig,
    useTableColumns,
    UseTableColumnsParams,
} from 'components/tables';
import { EntityBadge, NoData } from 'components/text';

import { CompanyLink } from 'features/domain/company';
import { ContractLink } from 'features/domain/contract';
import { CustomFieldsCol } from 'features/domain/custom-field';
import { EquipmentTypeBadge } from 'features/domain/equipment-type';
import { LocationLink } from 'features/domain/location';
import { ManufacturerBadge } from 'features/domain/manufacturer';
import { ModelBadge } from 'features/domain/model';
import { RegionLink } from 'features/domain/region';
import {
    TruckDto,
    TruckTableColumnsActionButtons,
} from 'features/domain/truck';
import { UNIT_MANAGEMENT_ROLES } from 'features/domain/user';

interface UseTrucksTableColumnsHook extends Pick<
    UseTableColumnsParams<TruckDto>,
    'sortBy' | 'sortDirection' | 'excludeSorter'
> {
    showActions?: boolean;
}

export const useTrucksTableColumns = ({
    showActions = true,
    ...params
}: UseTrucksTableColumnsHook = {}): TableProps<TruckDto>['columns'] => {
    const ns = 'truck:table';

    const actionsColumn: ColumnConfig<TruckDto> = {
        key: 'actions',
        roles: UNIT_MANAGEMENT_ROLES,
        title: false,
        align: 'center',
        fixed: 'end',
        render: (truck) => <TruckTableColumnsActionButtons truck={truck} />,
    };

    return useTableColumns({
        ns,
        columns: [
            {
                key: 'serialNumber',
                dataIndex: 'serialNumber',
                fixed: 'start',
                render: (serialNumber, { id }) => (
                    <EntityBadge to={PATHS.TRUCKS.DETAIL(id)}>
                        {serialNumber}
                    </EntityBadge>
                ),
                sortKey: 'serialNumber',
            },
            {
                key: 'model',
                dataIndex: 'model',
                render: (model) => <ModelBadge model={model} />,
                sortKey: 'model',
            },
            {
                key: 'operatingHours',
                dataIndex: 'operatingHours',
                sortKey: 'operatingHours',
            },
            {
                key: 'equipmentType',
                dataIndex: 'equipmentType',
                render: (equipmentType) => (
                    <EquipmentTypeBadge equipmentType={equipmentType} />
                ),
                sortKey: 'equipmentType',
            },
            {
                key: 'manufacturer',
                dataIndex: 'manufacturer',
                render: (manufacturer) => (
                    <ManufacturerBadge manufacturer={manufacturer} />
                ),
                sortKey: 'manufacturer',
            },
            {
                key: 'location',
                dataIndex: 'location',
                render: (location) => <LocationLink location={location} />,
                sortKey: 'location',
            },
            {
                key: 'company',
                dataIndex: 'location',
                render: ({ company }) => <CompanyLink company={company} />,
                sortKey: 'company',
            },
            {
                key: 'region',
                dataIndex: 'location',
                render: ({ region }) => <RegionLink region={region} />,
                sortKey: 'region',
            },
            {
                key: 'contract',
                dataIndex: 'contract',
                render: (contract) =>
                    contract ? (
                        <ContractLink contract={contract} />
                    ) : (
                        <NoData />
                    ),
                sortKey: 'contract',
            },
            {
                key: 'yearOfProduction',
                dataIndex: 'yearOfProduction',
                sortKey: 'yearOfProduction',
            },
            {
                key: 'description',
                dataIndex: 'description',
                width: 300,
            },
            {
                key: 'customFields',
                dataIndex: 'customFields',
                width: 300,
                render: (customFields) => (
                    <CustomFieldsCol customFields={customFields} />
                ),
            },
            ...(showActions ? [actionsColumn] : []),
        ],
        ...params,
    });
};
