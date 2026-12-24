import React from 'react';

import { TruckOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

import { AttachmentDto } from 'features/domain/attachment';
import { TruckLink } from 'features/domain/truck';

interface AttachmentTruckInfoCardProps {
    attachment: AttachmentDto;
}

export const AttachmentTruckInfoCard: React.FC<
    AttachmentTruckInfoCardProps
> = ({ attachment: { truck } }) => {
    const { t } = useTranslation('attachment', {
        keyPrefix: 'page.detail.truck',
    });

    const items: InfoCardProps['listItems'] = [
        {
            icon: <TruckOutlined />,
            title: `${t('truck')}:`,
            value: truck ? <TruckLink truck={truck} /> : '-',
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
