import React from 'react';

import {
    EnvironmentOutlined,
    GlobalOutlined,
    HomeOutlined,
} from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

import { CompanyLink } from 'features/domain/company';
import { LocationLink } from 'features/domain/location';
import { RegionLink } from 'features/domain/region';
import { TruckDto } from 'features/domain/truck';

interface TruckLocationDetailsCardProps {
    truck: TruckDto;
}

export const TruckLocationDetailsCard: React.FC<
    TruckLocationDetailsCardProps
> = ({ truck: { location } }) => {
    const { t } = useTranslation('truck', {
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
