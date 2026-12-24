import React from 'react';

import {
    CalendarOutlined,
    FileTextOutlined,
    InfoCircleOutlined,
    NumberOutlined,
    TagOutlined,
} from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

import { ModelBadge } from 'features/domain/model';
import { TruckDto } from 'features/domain/truck';

interface TruckGeneralInfoCardProps {
    truck: TruckDto;
}

export const TruckGeneralInfoCard: React.FC<TruckGeneralInfoCardProps> = ({
    truck,
}) => {
    const { t } = useTranslation('truck', { keyPrefix: 'page.detail.general' });

    const items: InfoCardProps['listItems'] = [
        {
            icon: <NumberOutlined />,
            title: `${t('serialNumber')}:`,
            value: truck.serialNumber,
        },
        {
            icon: <TagOutlined />,
            title: `${t('model')}:`,
            value: <ModelBadge model={truck.model} />,
        },
        {
            icon: <CalendarOutlined />,
            title: `${t('yearOfProduction')}:`,
            value: truck.yearOfProduction,
        },
        {
            icon: <FileTextOutlined />,
            title: `${t('description')}:`,
            value: truck.description || '-',
        },
    ];

    return (
        <InfoCard
            title={t('title')}
            icon={<InfoCircleOutlined />}
            listItems={items}
        />
    );
};
