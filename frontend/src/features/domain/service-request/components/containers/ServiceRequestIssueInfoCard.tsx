import React from 'react';

import {
    AppstoreOutlined,
    ExclamationCircleOutlined,
    WarningOutlined,
} from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

import { ServiceRequestDto } from 'features/domain/service-request';
import { ServiceRequestTypeBadge } from 'features/domain/service-request-type';

interface ServiceRequestIssueInfoCardProps {
    serviceRequest: ServiceRequestDto;
}

export const ServiceRequestIssueInfoCard: React.FC<
    ServiceRequestIssueInfoCardProps
> = ({ serviceRequest }) => {
    const { t } = useTranslation('serviceRequest', {
        keyPrefix: 'page.detail.issue',
    });

    const items: InfoCardProps['listItems'] = [
        {
            icon: <AppstoreOutlined />,
            title: `${t('requestType')}:`,
            value: (
                <ServiceRequestTypeBadge type={serviceRequest.requestType} />
            ),
        },
        {
            icon: <ExclamationCircleOutlined />,
            title: `${t('issueDescription')}:`,
            value: serviceRequest.issueDescription || '-',
        },
    ];

    return (
        <InfoCard
            title={t('title')}
            icon={<WarningOutlined />}
            listItems={items}
        />
    );
};
