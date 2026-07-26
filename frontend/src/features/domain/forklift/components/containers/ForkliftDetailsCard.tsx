import React from 'react';

import {
    ClockCircleOutlined,
    GroupOutlined,
    ToolOutlined,
    TruckOutlined,
} from '@ant-design/icons';
import { EquipmentTypeBadge } from 'features/domain/equipment-type';
import { ForkliftDto } from 'features/domain/forklift';
import { ManufacturerBadge } from 'features/domain/manufacturer';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

interface ForkliftDetailsCardProps {
    forklift: ForkliftDto;
}

export const ForkliftDetailsCard: React.FC<ForkliftDetailsCardProps> = ({
    forklift,
}) => {
    const { t } = useTranslation();
    const ns = 'forklift.page.detail.forklift';

    const items: InfoCardProps['listItems'] = [
        {
            icon: <ClockCircleOutlined />,
            title: `${t(`${ns}.operatingHours`)}:`,
            value: forklift.operatingHours,
        },
        {
            icon: <GroupOutlined />,
            title: `${t(`${ns}.manufacturer`)}:`,
            value: <ManufacturerBadge manufacturer={forklift.manufacturer} />,
        },
        {
            icon: <ToolOutlined />,
            title: `${t(`${ns}.equipmentType`)}:`,
            value: (
                <EquipmentTypeBadge equipmentType={forklift.equipmentType} />
            ),
        },
    ];

    return (
        <InfoCard
            title={t(`${ns}.title`)}
            icon={<TruckOutlined />}
            listItems={items}
        />
    );
};
