import React from 'react';

import {
    EnvironmentOutlined,
    GlobalOutlined,
    HomeOutlined,
} from '@ant-design/icons';
import { CompanyLink } from 'features/domain/company';
import { ForkliftComponentDto } from 'features/domain/forklift-component';
import { LocationLink } from 'features/domain/location';
import { RegionLink } from 'features/domain/region';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

interface ForkliftComponentLocationDetailsCardProps {
    forkliftComponent: ForkliftComponentDto;
}

export const ForkliftComponentLocationDetailsCard: React.FC<
    ForkliftComponentLocationDetailsCardProps
> = ({ forkliftComponent: { location } }) => {
    const { t } = useTranslation();
    const ns = 'forkliftComponent.page.detail.location';

    const items: InfoCardProps['listItems'] = [
        {
            icon: <EnvironmentOutlined />,
            title: `${t(`${ns}.location`)}:`,
            value: <LocationLink location={location} />,
        },
        {
            icon: <GlobalOutlined />,
            title: `${t(`${ns}.region`)}:`,
            value: <RegionLink region={location.region} />,
        },
        {
            icon: <HomeOutlined />,
            title: `${t(`${ns}.company`)}:`,
            value: <CompanyLink company={location.company} />,
        },
    ];

    return (
        <InfoCard
            title={t(`${ns}.title`)}
            icon={<HomeOutlined />}
            listItems={items}
        />
    );
};
