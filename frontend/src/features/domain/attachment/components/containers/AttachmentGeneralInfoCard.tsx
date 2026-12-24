import React from 'react';

import {
    CalendarOutlined,
    FileTextOutlined,
    InfoCircleOutlined,
    NumberOutlined,
    TagOutlined,
} from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers/card';

import { AttachmentDto } from 'features/domain/attachment';
import { ModelBadge } from 'features/domain/model';

interface AttachmentGeneralInfoCardProps {
    attachment: AttachmentDto;
}

export const AttachmentGeneralInfoCard: React.FC<
    AttachmentGeneralInfoCardProps
> = ({ attachment }) => {
    const { t } = useTranslation('attachment', {
        keyPrefix: 'page.detail.general',
    });

    const items: InfoCardProps['listItems'] = [
        {
            icon: <NumberOutlined />,
            title: `${t('serialNumber')}:`,
            value: attachment.serialNumber,
        },
        {
            icon: <TagOutlined />,
            title: `${t('model')}:`,
            value: <ModelBadge model={attachment.model} />,
        },
        {
            icon: <CalendarOutlined />,
            title: `${t('yearOfProduction')}:`,
            value: attachment.yearOfProduction,
        },
        {
            icon: <FileTextOutlined />,
            title: `${t('description')}:`,
            value: attachment.description || '-',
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
