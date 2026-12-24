import React from 'react';

import { CalendarOutlined, ClockCircleOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

import dayjs from 'features/dates';

import { ServiceRequestDto } from 'features/domain/service-request';

interface ServiceRequestGeneralInfoCardProps {
    serviceRequest: ServiceRequestDto;
}

export const ServiceRequestPreferredDateTimeCard: React.FC<
    ServiceRequestGeneralInfoCardProps
> = ({ serviceRequest }) => {
    const { t } = useTranslation('serviceRequest', {
        keyPrefix: 'page.detail.preferredExecutionDateTime',
    });

    const items: InfoCardProps['listItems'] = [
        {
            icon: <CalendarOutlined />,
            title: `${t('preferredExecutionDate')}:`,
            value: serviceRequest.preferredExecutionDate
                ? dayjs(
                      serviceRequest.preferredExecutionDate,
                      'YYYY-MM-DD',
                  ).format('L')
                : '-',
        },
        {
            icon: <ClockCircleOutlined />,
            title: `${t('preferredExecutionTime')}:`,
            value: serviceRequest.preferredExecutionTime
                ? dayjs(serviceRequest.preferredExecutionTime, 'HH:mm').format(
                      'LT',
                  )
                : '-',
        },
    ];

    return (
        <InfoCard
            title={t('title')}
            icon={<ClockCircleOutlined />}
            listItems={items}
        />
    );
};
