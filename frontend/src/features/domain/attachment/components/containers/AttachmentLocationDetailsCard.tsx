import React from 'react';

import {
    EnvironmentOutlined,
    GlobalOutlined,
    HomeOutlined,
} from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

import { AttachmentDto } from 'features/domain/attachment';
import { CompanyLink } from 'features/domain/company';
import { LocationLink } from 'features/domain/location';
import { RegionLink } from 'features/domain/region';

interface AttachmentLocationDetailsCardProps {
    attachment: AttachmentDto;
}

export const AttachmentLocationDetailsCard: React.FC<
    AttachmentLocationDetailsCardProps
> = ({ attachment: { location } }) => {
    const { t } = useTranslation('attachment', {
        keyPrefix: 'page.detail.location',
    });

    const items: InfoCardProps['listItems'] = [
        {
            icon: <EnvironmentOutlined />,
            title: `${t('location')}:`,
            value: <LocationLink location={location} />,
        },
        {
            icon: <GlobalOutlined />,
            title: `${t('region')}:`,
            value: <RegionLink region={location.region} />,
        },
        {
            icon: <HomeOutlined />,
            title: `${t('company')}:`,
            value: location.company ? (
                <CompanyLink company={location.company} />
            ) : (
                '-'
            ),
        },
    ];

    return (
        <InfoCard
            title={t('title')}
            icon={<HomeOutlined />}
            listItems={items}
        />
    );
};
