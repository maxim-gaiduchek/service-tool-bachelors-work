import React from 'react';

import {
    CheckCircleOutlined,
    EditOutlined,
    FileTextOutlined,
    InfoCircleOutlined,
} from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';
import { DeletedStatus } from 'components/text';

import { RegionDto } from 'features/domain/region';

interface RegionGeneralInfoCardProps {
    region: RegionDto;
}

export const RegionGeneralInfoCard: React.FC<RegionGeneralInfoCardProps> = ({
    region,
}) => {
    const { t } = useTranslation('region', {
        keyPrefix: 'page.detail.general',
    });

    const items: InfoCardProps['listItems'] = [
        {
            icon: <EditOutlined />,
            title: `${t('name')}:`,
            value: (
                <DeletedStatus deleted={region.deleted}>
                    {region.name}
                </DeletedStatus>
            ),
        },
        {
            icon: <FileTextOutlined />,
            title: `${t('description')}:`,
            value: region.description || '-',
        },
        {
            icon: <CheckCircleOutlined />,
            title: `${t('status')}:`,
            value: <DeletedStatus deleted={region.deleted} />,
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
