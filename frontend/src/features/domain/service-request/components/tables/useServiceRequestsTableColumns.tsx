import { TableProps } from 'antd';
import { PATHS } from 'app/router/paths';
import { useTranslation } from 'react-i18next';

import {
    ColumnConfig,
    useTableColumns,
    UseTableColumnsParams,
} from 'components/tables';
import { EntityBadge } from 'components/text';

import dayjs from 'features/dates';

import { CustomFieldsCol } from 'features/domain/custom-field';
import {
    ServiceRequestDto,
    ServiceRequestsSortVariant,
    ServiceRequestTableColumnsActionButtons,
} from 'features/domain/service-request';
import { ServiceRequestStatusBadge } from 'features/domain/service-request-status';
import { ServiceRequestTypeBadge } from 'features/domain/service-request-type';
import { UnitsLinksCol } from 'features/domain/unit';
import {
    SERVICE_REQUEST_PROCESSING_ROLES,
    UserBadge,
} from 'features/domain/user';

interface UseServiceRequestsTableColumnsHook extends Pick<
    UseTableColumnsParams<ServiceRequestDto, ServiceRequestsSortVariant>,
    'sortBy' | 'sortDirection' | 'excludeSorter'
> {
    showActions?: boolean;
}

export const useServiceRequestsTableColumns = ({
    showActions = true,
    ...props
}: UseServiceRequestsTableColumnsHook = {}): TableProps<ServiceRequestDto>['columns'] => {
    const { t } = useTranslation();
    const ns = 'serviceRequest:table';

    const actionsColumn: ColumnConfig<
        ServiceRequestDto,
        ServiceRequestsSortVariant
    > = {
        key: 'actions',
        roles: SERVICE_REQUEST_PROCESSING_ROLES,
        title: false,
        align: 'center',
        fixed: 'end',
        render: (serviceRequest) => (
            <ServiceRequestTableColumnsActionButtons
                serviceRequest={serviceRequest}
            />
        ),
    };

    return useTableColumns<ServiceRequestDto, ServiceRequestsSortVariant>({
        ns,
        columns: [
            {
                key: 'id',
                dataIndex: 'id',
                minWidth: 70,
                fixed: 'start',
                render: (id) => (
                    <EntityBadge to={PATHS.SERVICE.REQUESTS.DETAIL(id)}>
                        {id}
                    </EntityBadge>
                ),
                sortKey: 'id',
            },
            {
                key: 'createdAt',
                dataIndex: 'createdAt',
                render: (createdAt) => dayjs(createdAt).format('L LT'),
                sortKey: 'createdAt',
            },
            {
                key: 'requestType',
                dataIndex: 'requestType',
                render: (requestType) => (
                    <ServiceRequestTypeBadge type={requestType} />
                ),
                sortKey: 'requestType',
            },
            {
                key: 'requestStatus',
                dataIndex: 'requestStatus',
                render: (requestStatus) => (
                    <ServiceRequestStatusBadge status={requestStatus} />
                ),
                sortKey: 'requestStatus',
            },
            {
                key: 'createdByContactPerson',
                dataIndex: 'createdByContactPerson',
                render: (createdByContactPerson) => (
                    <UserBadge user={createdByContactPerson} />
                ),
                sortKey: 'createdByContactPerson',
            },
            {
                key: 'units',
                dataIndex: 'units',
                render: (units) => <UnitsLinksCol units={units} />,
                sortKey: 'unit',
            },
            {
                key: 'issueDescription',
                title: t(`${ns}.columns.issueDescription`),
                dataIndex: 'issueDescription',
                width: 300,
            },
            {
                key: 'preferredExecutionDateTime',
                render: (
                    _,
                    { preferredExecutionDate, preferredExecutionTime },
                ) => {
                    if (!preferredExecutionDate && !preferredExecutionTime) {
                        return null;
                    }
                    if (preferredExecutionDate && preferredExecutionTime) {
                        return dayjs(
                            `${preferredExecutionDate} ${preferredExecutionTime}`,
                            'YYYY-MM-DD HH:mm',
                        ).format('L LT');
                    }
                    return dayjs(preferredExecutionDate, 'YYYY-MM-DD').format(
                        'L',
                    );
                },
                sortKey: 'preferredExecutionDateTime',
            },
            {
                key: 'resultComment',
                dataIndex: 'resultComment',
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
        ...props,
    });
};
