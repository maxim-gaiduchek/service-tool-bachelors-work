import React from 'react';

import { GroupOutlined, ToolOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

import { AttachmentDto } from 'features/domain/attachment';
import { EquipmentTypeBadge } from 'features/domain/equipment-type';
import { ManufacturerBadge } from 'features/domain/manufacturer';

interface AttachmentDetailsCardProps {
    attachment: AttachmentDto;
}

export const AttachmentDetailsCard: React.FC<AttachmentDetailsCardProps> = ({
    attachment: { manufacturer, equipmentType },
}) => {
    const { t } = useTranslation('attachment', {
        keyPrefix: 'page.detail.attachment',
    });

    const items: InfoCardProps['listItems'] = [
        {
            icon: <GroupOutlined />,
            title: `${t('manufacturer')}:`,
            value: <ManufacturerBadge manufacturer={manufacturer} />,
        },
        {
            icon: <ToolOutlined />,
            title: `${t('equipmentType')}:`,
            value: <EquipmentTypeBadge equipmentType={equipmentType} />,
        },
    ];

    return (
        <InfoCard
            title={t('title')}
            icon={<ToolOutlined />}
            listItems={items}
        />
    );
};
