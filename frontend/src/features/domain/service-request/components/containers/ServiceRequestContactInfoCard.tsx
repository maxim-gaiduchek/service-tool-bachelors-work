import React from 'react';

import {
    ContactsOutlined,
    HomeOutlined,
    TeamOutlined,
} from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

import { CompanyLink } from 'features/domain/company';
import { ServiceRequestDto } from 'features/domain/service-request';
import { UserBadge } from 'features/domain/user';

interface ServiceRequestContactInfoCardProps {
    serviceRequest: ServiceRequestDto;
}

export const ServiceRequestContactInfoCard: React.FC<
    ServiceRequestContactInfoCardProps
> = ({ serviceRequest: { createdByContactPerson } }) => {
    const { company } = createdByContactPerson;

    const { t } = useTranslation('serviceRequest', {
        keyPrefix: 'page.detail.contact',
    });

    const items: InfoCardProps['listItems'] = [
        {
            icon: <ContactsOutlined />,
            title: `${t('contactPerson')}:`,
            value: <UserBadge user={createdByContactPerson} />,
        },
        {
            icon: <HomeOutlined />,
            title: `${t('company')}:`,
            value: <CompanyLink company={company} />,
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
