import React from 'react';

import { GroupOutlined, ToolOutlined } from '@ant-design/icons';
import { EquipmentTypeBadge } from 'features/domain/equipment-type';
import { ForkliftComponentDto } from 'features/domain/forklift-component';
import { ManufacturerBadge } from 'features/domain/manufacturer';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

interface ForkliftComponentDetailsCardProps {
    forkliftComponent: ForkliftComponentDto;
}

export const ForkliftComponentDetailsCard: React.FC<
    ForkliftComponentDetailsCardProps
> = ({ forkliftComponent: { manufacturer, equipmentType } }) => {
    const { t } = useTranslation();
    const ns = 'forkliftComponent.page.detail.forkliftComponent';

    const items: InfoCardProps['listItems'] = [
        {
            icon: <GroupOutlined />,
            title: `${t(`${ns}.manufacturer`)}:`,
            value: <ManufacturerBadge manufacturer={manufacturer} />,
        },
        {
            icon: <ToolOutlined />,
            title: `${t(`${ns}.equipmentType`)}:`,
            value: <EquipmentTypeBadge equipmentType={equipmentType} />,
        },
    ];

    return (
        <InfoCard
            title={t(`${ns}.title`)}
            icon={<ToolOutlined />}
            listItems={items}
        />
    );
};
