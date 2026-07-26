import React from 'react';

import { CalendarOutlined, ClockCircleOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { ServiceRequestDto } from 'features/domain/service-request';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

interface ServiceRequestGeneralInfoCardProps {
    serviceRequest: ServiceRequestDto;
}

export const ServiceRequestPreferredDateTimeCard: React.FC<
    ServiceRequestGeneralInfoCardProps
> = ({ serviceRequest }) => {
    const { t } = useTranslation();
    const ns = 'serviceRequest.page.detail.preferredExecutionDateTime';

    const items: InfoCardProps['listItems'] = [
        {
            icon: <CalendarOutlined />,
            title: `${t(`${ns}.preferredExecutionDate`)}:`,
            value: serviceRequest.preferredExecutionDate
                ? dayjs(
                      serviceRequest.preferredExecutionDate,
                      'YYYY-MM-DD',
                  ).format('L')
                : '-',
        },
        {
            icon: <ClockCircleOutlined />,
            title: `${t(`${ns}.preferredExecutionTime`)}:`,
            value: serviceRequest.preferredExecutionTime
                ? dayjs(serviceRequest.preferredExecutionTime, 'HH:mm').format(
                      'LT',
                  )
                : '-',
        },
    ];

    return (
        <InfoCard
            title={t(`${ns}.title`)}
            icon={<ClockCircleOutlined />}
            listItems={items}
        />
    );
};
