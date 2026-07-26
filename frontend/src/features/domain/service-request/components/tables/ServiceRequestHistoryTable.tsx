import React from 'react';

import { Typography } from 'antd';
import { HistoryTable } from 'features/domain/history';
import { ServiceRequestDto } from 'features/domain/service-request';
import {
    useServiceRequestChangeItemConfig,
    useServiceRequestHistoryActionConfig,
} from 'features/domain/service-request/components/tables/helpers';
import { useTranslation } from 'react-i18next';

import { StretchedFlex } from 'components/containers';

interface ServiceRequestHistoryTableProps {
    serviceRequest: ServiceRequestDto;
}

export const ServiceRequestHistoryTable: React.FC<
    ServiceRequestHistoryTableProps
> = ({ serviceRequest }) => {
    const { t } = useTranslation();
    const ns = 'serviceRequest.page.detail.history.table';

    const serviceRequestActionConfigs = useServiceRequestHistoryActionConfig();
    const serviceRequestChangeItemConfigs = useServiceRequestChangeItemConfig();

    return (
        <StretchedFlex vertical byWidth>
            <Typography.Title level={3}>{t(`${ns}.header.title`)}</Typography.Title>
            <HistoryTable
                entityId={serviceRequest.id}
                entityType="SERVICE_REQUEST"
                actionConfigs={serviceRequestActionConfigs}
                changeItemConfigs={serviceRequestChangeItemConfigs}
                ns={ns}
            />
        </StretchedFlex>
    );
};
