import { TableProps } from 'antd';
import { PATHS } from 'app/router';
import { CompanyLink } from 'features/domain/company';
import { EquipmentTypeBadge } from 'features/domain/equipment-type';
import { ForkliftLink } from 'features/domain/forklift';
import {
    ForkliftComponentDto,
    ForkliftComponentTableColumnsActionButtons,
} from 'features/domain/forklift-component';
import { LocationLink } from 'features/domain/location';
import { ManufacturerBadge } from 'features/domain/manufacturer';
import { RegionLink } from 'features/domain/region';

import {
    ColumnConfig,
    useTableColumns,
    UseTableColumnsParams,
} from 'components/tables';
import { LinkText } from 'components/text';

interface UseForkliftComponentsTableColumnsHook extends Pick<
    UseTableColumnsParams<ForkliftComponentDto>,
    'sortBy' | 'sortDirection' | 'excludeSorter'
> {
    showActions?: boolean;
}

export const useForkliftComponentsTableColumns = ({
    showActions = true,
    ...params
}: UseForkliftComponentsTableColumnsHook = {}): TableProps<ForkliftComponentDto>['columns'] => {
    const ns = 'forkliftComponent.table';

    const actionsColumn: ColumnConfig<ForkliftComponentDto> = {
        key: 'actions',
        title: false,
        align: 'center',
        fixed: 'end',
        render: (forkliftComponent) => (
            <ForkliftComponentTableColumnsActionButtons
                forkliftComponent={forkliftComponent}
            />
        ),
    };

    return useTableColumns({
        ns,
        columns: [
            {
                key: 'serialNumber',
                dataIndex: 'serialNumber',
                fixed: 'start',
                render: (serialNumber, { id }) => (
                    <LinkText to={PATHS.FORKLIFTS.ATTACHMENTS.DETAIL(id)}>
                        {serialNumber}
                    </LinkText>
                ),
                sortKey: 'serialNumber',
            },
            {
                key: 'model',
                dataIndex: 'model',
                sortKey: 'model',
            },
            {
                key: 'forklift',
                dataIndex: 'forklift',
                render: (forklift) =>
                    forklift && <ForkliftLink forklift={forklift} />,
                sortKey: 'forklift',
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
            /* {
                key: 'contract',
                dataIndex: 'contract',
                render: (contract) =>
                    contract ? (
                        <LinkText
                            to={PATHS.COMPANIES.CONTRACTS.DETAIL(contract.id)}
                        >
                            #{contract.id}
                        </LinkText>
                    ) : (
                        <NoData />
                    ),
                sorter: true,
                sortOrder:
                    sortBy === 'contract' && sortDirection
                        ? toAntSortDirectionMap[sortDirection]
                        : undefined,
                sortKey: 'contract',
            }, */ // TODO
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
            ...(showActions ? [actionsColumn] : []),
        ],
        ...params,
    });
};
