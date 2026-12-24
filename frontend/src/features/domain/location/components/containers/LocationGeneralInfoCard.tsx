import React from 'react';

import {
    CheckCircleOutlined,
    EditOutlined,
    EnvironmentOutlined,
    FileTextOutlined,
    GlobalOutlined,
    HomeOutlined,
    InfoCircleOutlined,
} from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';
import { DeletedStatus } from 'components/text';

import { CompanyLink } from 'features/domain/company';
import { LocationDto } from 'features/domain/location';
import { RegionLink } from 'features/domain/region';

interface LocationGeneralInfoCardProps {
    location: LocationDto;
}

export const LocationGeneralInfoCard: React.FC<
    LocationGeneralInfoCardProps
> = ({ location }) => {
    const { t } = useTranslation('location', {
        keyPrefix: 'page.detail.general',
    });

    const items: InfoCardProps['listItems'] = [
        {
            icon: <EditOutlined />,
            title: `${t('name')}:`,
            value: (
                <DeletedStatus deleted={location.deleted}>
                    {location.name}
                </DeletedStatus>
            ),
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
        {
            icon: <EnvironmentOutlined />,
            title: `${t('address')}:`,
            value: location.address || '-',
        },
        {
            icon: <FileTextOutlined />,
            title: `${t('description')}:`,
            value: location.description || '-',
        },
        {
            icon: <CheckCircleOutlined />,
            title: `${t('status')}:`,
            value: <DeletedStatus deleted={location.deleted} />,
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
