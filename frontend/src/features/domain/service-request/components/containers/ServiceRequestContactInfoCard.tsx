import React from 'react';

import {
    ContactsOutlined,
    HomeOutlined,
    TeamOutlined,
} from '@ant-design/icons';
import { useTranslation } from 'react-i18next';
import { InfoCard, InfoCardProps } from 'components/containers';
import { ServiceRequestDto } from 'features/domain/service-request';
import { UserBadge } from 'features/domain/user';
import { CompanyLink } from 'features/domain/company';

interface ServiceRequestContactInfoCardProps {
    serviceRequest: ServiceRequestDto;
}

export const ServiceRequestContactInfoCard: React.FC<
    ServiceRequestContactInfoCardProps
> = ({ serviceRequest: { createdByContactPerson } }) => {
    const { company } = createdByContactPerson;

    const { t } = useTranslation();
    const ns = 'serviceRequest.page.detail.contact';

    const items: InfoCardProps['listItems'] = [
        {
            icon: <ContactsOutlined />,
            title: `${t(`${ns}.contactPerson`)}:`,
            value: <UserBadge user={createdByContactPerson} />,
        },
        {
            icon: <HomeOutlined />,
            title: `${t(`${ns}.company`)}:`,
            value: <CompanyLink company={company} />,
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
