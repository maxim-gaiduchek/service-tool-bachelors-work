import React, { useMemo } from 'react';

import { Flex } from 'antd';
import { useTranslation } from 'react-i18next';

import { PersonalChatButton } from 'features/domain/chat';
import {
    ContactPersonCompanyInfoCard,
    ContactPersonDto,
} from 'features/domain/contact-person';
import { CustomFieldsCard } from 'features/domain/custom-field';
import { ServiceRequestsTableSection } from 'features/domain/service-request';
import { UserContactsInfoCard, UserDetailsLayout } from 'features/domain/user';

interface ContactPersonDetailsContainerProps {
    contactPerson: ContactPersonDto;
}

export const ContactPersonDetailsContainer: React.FC<
    ContactPersonDetailsContainerProps
> = ({ contactPerson }) => {
    const { t } = useTranslation('contactPerson', {
        keyPrefix: 'page.detail.serviceRequests',
    });

    const serviceRequestsParams = useMemo(
        () => ({ createdByContactPersonIds: [contactPerson.id] }),
        [contactPerson.id],
    );

    return (
        <Flex vertical gap="large">
            <UserDetailsLayout
                avatars={contactPerson.avatars}
                avatarExtra={<PersonalChatButton user={contactPerson} />}
            >
                <UserContactsInfoCard user={contactPerson} />
                <ContactPersonCompanyInfoCard contactPerson={contactPerson} />
                <CustomFieldsCard
                    entityType="USER"
                    entityId={contactPerson.id}
                />
            </UserDetailsLayout>
            <ServiceRequestsTableSection
                title={t('title')}
                filterParams={serviceRequestsParams}
            />
        </Flex>
    );
};
