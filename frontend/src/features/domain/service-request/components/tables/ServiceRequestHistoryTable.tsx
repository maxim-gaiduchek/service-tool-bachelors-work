import React from 'react';

import { useTranslation } from 'react-i18next';

import { HistorySection, HistoryTable } from 'features/domain/history';
import { ServiceRequestDto } from 'features/domain/service-request';
import {
    useServiceRequestChangeItemConfig,
    useServiceRequestHistoryActionConfig,
} from 'features/domain/service-request/components/tables/helpers';

interface ServiceRequestHistoryTableProps {
    serviceRequest: ServiceRequestDto;
}

export const ServiceRequestHistoryTable: React.FC<
    ServiceRequestHistoryTableProps
> = ({ serviceRequest }) => {
    const { t } = useTranslation();
    const ns = 'serviceRequest:page.detail.history.table';

    const serviceRequestActionConfigs = useServiceRequestHistoryActionConfig();
    const serviceRequestChangeItemConfigs = useServiceRequestChangeItemConfig();

    return (
        <HistorySection title={t(`${ns}.header.title`)}>
            <HistoryTable
                entityId={serviceRequest.id}
                entityType="SERVICE_REQUEST"
                actionConfigs={serviceRequestActionConfigs}
                changeItemConfigs={serviceRequestChangeItemConfigs}
                ns={ns}
            />
        </HistorySection>
    );
};
