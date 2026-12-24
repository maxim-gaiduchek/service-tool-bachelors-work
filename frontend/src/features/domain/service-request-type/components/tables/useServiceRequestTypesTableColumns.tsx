import {
    ServiceRequestTypeDto,
    ServiceRequestTypeEmergencyFlagCheckbox,
    ServiceRequestTypeTableColumnsActionButtons,
} from 'features/domain/service-request-type';
import {
    compareTranslationsMaps,
    fetchTranslationOrFallback,
    useLanguageConfig,
} from 'features/lang';

import { useTableColumns } from 'components/tables';
import { DeletedStatus } from 'components/text';

export const useServiceRequestTypesTableColumns = () => {
    const { lang } = useLanguageConfig();
    return useTableColumns<ServiceRequestTypeDto>({
        ns: 'serviceRequestType:table',
        columns: [
            {
                key: 'name',
                dataIndex: 'names',
                width: 300,
                sorter: (a, b) =>
                    compareTranslationsMaps(a.names, b.names, lang),
                defaultSortOrder: 'ascend',
                render: (names, { deleted }) => (
                    <DeletedStatus deleted={deleted}>
                        {fetchTranslationOrFallback(names, lang)}
                    </DeletedStatus>
                ),
            },
            {
                key: 'description',
                dataIndex: 'descriptions',
                render: (descriptions) =>
                    fetchTranslationOrFallback(descriptions, lang),
            },
            {
                key: 'emergencyFlag',
                render: (_, type) => (
                    <ServiceRequestTypeEmergencyFlagCheckbox type={type} />
                ),
            },
            {
                key: 'actions',
                title: false,
                width: 150,
                align: 'center',
                fixed: 'end',
                render: (serviceRequestType) => (
                    <ServiceRequestTypeTableColumnsActionButtons
                        serviceRequestType={serviceRequestType}
                    />
                ),
            },
        ],
    });
};
