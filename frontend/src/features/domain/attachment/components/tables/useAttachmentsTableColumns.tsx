import { TableProps } from 'antd';
import { PATHS } from 'app/router';

import {
    ColumnConfig,
    useTableColumns,
    UseTableColumnsParams,
} from 'components/tables';
import { EntityBadge, NoData } from 'components/text';

import {
    AttachmentDto,
    AttachmentTableColumnsActionButtons,
} from 'features/domain/attachment';
import { CompanyLink } from 'features/domain/company';
import { ContractLink } from 'features/domain/contract';
import { CustomFieldsCol } from 'features/domain/custom-field';
import { EquipmentTypeBadge } from 'features/domain/equipment-type';
import { LocationLink } from 'features/domain/location';
import { ManufacturerBadge } from 'features/domain/manufacturer';
import { ModelBadge } from 'features/domain/model';
import { RegionLink } from 'features/domain/region';
import { TruckLink } from 'features/domain/truck';
import { UNIT_MANAGEMENT_ROLES } from 'features/domain/user';

interface UseAttachmentsTableColumnsHook extends Pick<
    UseTableColumnsParams<AttachmentDto>,
    'sortBy' | 'sortDirection' | 'excludeSorter'
> {
    showActions?: boolean;
}

export const useAttachmentsTableColumns = ({
    showActions = true,
    ...params
}: UseAttachmentsTableColumnsHook = {}): TableProps<AttachmentDto>['columns'] => {
    const ns = 'attachment:table';

    const actionsColumn: ColumnConfig<AttachmentDto> = {
        key: 'actions',
        roles: UNIT_MANAGEMENT_ROLES,
        title: false,
        align: 'center',
        fixed: 'end',
        render: (attachment) => (
            <AttachmentTableColumnsActionButtons attachment={attachment} />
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
                    <EntityBadge to={PATHS.TRUCKS.ATTACHMENTS.DETAIL(id)}>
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
                key: 'truck',
                dataIndex: 'truck',
                render: (truck) => truck && <TruckLink truck={truck} />,
                sortKey: 'truck',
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
