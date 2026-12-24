import React from 'react';

import {
    ClockCircleOutlined,
    GroupOutlined,
    ToolOutlined,
    TruckOutlined,
} from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

import { EquipmentTypeBadge } from 'features/domain/equipment-type';
import { ManufacturerBadge } from 'features/domain/manufacturer';
import { TruckDto } from 'features/domain/truck';

interface TruckDetailsCardProps {
    truck: TruckDto;
}

export const TruckDetailsCard: React.FC<TruckDetailsCardProps> = ({
    truck,
}) => {
    const { t } = useTranslation('truck', {
        keyPrefix: 'page.detail.truck',
    });

    const items: InfoCardProps['listItems'] = [
        {
            icon: <ClockCircleOutlined />,
            title: `${t('operatingHours')}:`,
            value: truck.operatingHours,
        },
        {
            icon: <GroupOutlined />,
            title: `${t('manufacturer')}:`,
            value: <ManufacturerBadge manufacturer={truck.manufacturer} />,
        },
        {
            icon: <ToolOutlined />,
            title: `${t('equipmentType')}:`,
            value: <EquipmentTypeBadge equipmentType={truck.equipmentType} />,
        },
    ];

    return (
        <InfoCard
            title={t('title')}
            icon={<TruckOutlined />}
            listItems={items}
        />
    );
};
