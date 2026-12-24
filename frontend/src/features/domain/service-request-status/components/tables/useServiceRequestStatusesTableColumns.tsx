import {
    compareServiceRequestStatusesByStatusGroups,
    ServiceRequestStatusBadge,
    ServiceRequestStatusDefaultFlagCheckbox,
    ServiceRequestStatusDto,
    ServiceRequestStatusEmergencyFlagCheckbox,
    ServiceRequestStatusTableColumnsActionButtons,
} from 'features/domain/service-request-status';
import {
    compareTranslationsMaps,
    fetchTranslationOrFallback,
    useLanguageConfig,
} from 'features/lang';

import { useTableColumns } from 'components/tables';
import { DeletedStatus } from 'components/text';

export const useServiceRequestStatusesTableColumns = () => {
    const { lang } = useLanguageConfig();
    return useTableColumns<ServiceRequestStatusDto>({
        ns: 'serviceRequestStatus:table',
        columns: [
            {
                key: 'name',
                dataIndex: 'names',
                width: 300,
                sorter: (a, b) =>
                    compareTranslationsMaps(a.names, b.names, lang),
                render: (names, { deleted }) => (
                    <DeletedStatus deleted={deleted}>
                        {fetchTranslationOrFallback(names, lang)}
                    </DeletedStatus>
                ),
            },
            {
                key: 'statusGroup',
                dataIndex: 'statusGroup',
                sorter: (a, b) =>
                    compareServiceRequestStatusesByStatusGroups(a, b, lang),
                defaultSortOrder: 'ascend',
                render: (statusGroup) => (
                    <ServiceRequestStatusBadge statusGroup={statusGroup} />
                ),
            },
            {
                key: 'description',
                dataIndex: 'descriptions',
                render: (descriptions) =>
                    fetchTranslationOrFallback(descriptions, lang),
            },
            {
                key: 'defaultFlag',
                render: (_, status) =>
                    status.statusGroup === 'PENDING' && (
                        <ServiceRequestStatusDefaultFlagCheckbox
                            status={status}
                        />
                    ),
            },
            {
                key: 'emergencyFlag',
                render: (_, status) =>
                    status.statusGroup === 'PENDING' && (
                        <ServiceRequestStatusEmergencyFlagCheckbox
                            status={status}
                        />
                    ),
            },
            {
                key: 'actions',
                title: false,
                width: 150,
                align: 'center',
                fixed: 'end',
                render: (serviceRequestStatus) => (
                    <ServiceRequestStatusTableColumnsActionButtons
                        serviceRequestStatus={serviceRequestStatus}
                    />
                ),
            },
        ],
    });
};
