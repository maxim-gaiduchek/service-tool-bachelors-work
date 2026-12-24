import React from 'react';

import {
    EnvironmentOutlined,
    HomeOutlined,
    TeamOutlined,
} from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

import { CompanyLink } from 'features/domain/company';
import { ContactPersonDto } from 'features/domain/contact-person';
import { LocationLink } from 'features/domain/location';

interface ContactPersonCompanyInfoCardProps {
    contactPerson: ContactPersonDto;
}

export const ContactPersonCompanyInfoCard: React.FC<
    ContactPersonCompanyInfoCardProps
> = ({ contactPerson }) => {
    const { t } = useTranslation('contactPerson', {
        keyPrefix: 'page.detail.company',
    });

    const items: InfoCardProps['listItems'] = [
        {
            icon: <HomeOutlined />,
            title: `${t('company')}:`,
            value: <CompanyLink company={contactPerson.company} />,
        },
        {
            icon: <EnvironmentOutlined />,
            title: `${t('locations')}:`,
            value: (contactPerson.locations ?? []).map((location) => (
                <LocationLink key={location.id} location={location} />
            )),
        },
    ];

    return (
        <InfoCard
            title={t('title')}
            icon={<TeamOutlined />}
            listItems={items}
        />
    );
};
