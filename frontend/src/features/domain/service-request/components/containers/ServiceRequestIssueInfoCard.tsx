import React from 'react';

import {
    AppstoreOutlined,
    ExclamationCircleOutlined,
    WarningOutlined,
} from '@ant-design/icons';
import { ServiceRequestDto } from 'features/domain/service-request';
import { ServiceRequestTypeBadge } from 'features/domain/service-request-type';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

interface ServiceRequestIssueInfoCardProps {
    serviceRequest: ServiceRequestDto;
}

export const ServiceRequestIssueInfoCard: React.FC<
    ServiceRequestIssueInfoCardProps
> = ({ serviceRequest }) => {
    const { t } = useTranslation();
    const ns = 'serviceRequest.page.detail.issue';

    const items: InfoCardProps['listItems'] = [
        {
            icon: <AppstoreOutlined />,
            title: `${t(`${ns}.requestType`)}:`,
            value: (
                <ServiceRequestTypeBadge type={serviceRequest.requestType} />
            ),
        },
        {
            icon: <ExclamationCircleOutlined />,
            title: `${t(`${ns}.issueDescription`)}:`,
            value: serviceRequest.issueDescription || '-',
        },
    ];

    return (
        <InfoCard
            title={t(`${ns}.title`)}
            icon={<WarningOutlined />}
            listItems={items}
        />
    );
};
