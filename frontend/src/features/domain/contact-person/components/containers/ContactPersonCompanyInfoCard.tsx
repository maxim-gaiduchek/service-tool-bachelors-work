import React from 'react';

import {
    EnvironmentOutlined,
    HomeOutlined,
    TeamOutlined,
} from '@ant-design/icons';
import { useTranslation } from 'react-i18next';
import { LocationsLinksCol } from 'features/domain/location';
import { InfoCard, InfoCardProps } from 'components/containers';
import { CompanyLink } from 'features/domain/company';
import { ContactPersonDto } from 'features/domain/contact-person';

interface ContactPersonCompanyInfoCardProps {
    contactPerson: ContactPersonDto;
}

export const ContactPersonCompanyInfoCard: React.FC<
    ContactPersonCompanyInfoCardProps
> = ({ contactPerson }) => {
    const { t } = useTranslation();
    const ns = 'contactPerson.page.detail.company';

    const items: InfoCardProps['listItems'] = [
        {
            icon: <HomeOutlined />,
            title: `${t(`${ns}.company`)}:`,
            value: <CompanyLink company={contactPerson.company} />,
        },
        {
            icon: <EnvironmentOutlined />,
            title: `${t(`${ns}.locations`)}:`,
            value:
                contactPerson.locations &&
                contactPerson.locations.length > 0 ? (
                    <LocationsLinksCol locations={contactPerson.locations} />
                ) : (
                    '-'
                ),
        },
    ];

    return (
        <InfoCard
            title={t(`${ns}.title`)}
            icon={<TeamOutlined />}
            listItems={items}
        />
    );
};
