import React from 'react';

import { ContactsOutlined, PlusOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { SectionHeader } from 'components/text';

import { useContactPersonCreationModal } from 'features/domain/contact-person';
import { LocationDto } from 'features/domain/location';
import { USER_MANAGEMENT_ROLES } from 'features/domain/user';

interface LocationContactPeopleTableHeaderProps {
    location: LocationDto;
}

export const LocationContactPeopleTableHeader: React.FC<
    LocationContactPeopleTableHeaderProps
> = ({ location }) => {
    const { t } = useTranslation('location', {
        keyPrefix: 'page.detail.contactPerson.table.header',
    });

    const {
        modal: contactPersonCreationModal,
        show: showContactPersonCreationModal,
    } = useContactPersonCreationModal({ defaultLocations: [location] });

    return (
        <>
            <SectionHeader
                title={t('title')}
                icon={<ContactsOutlined />}
                extra={
                    <GuardedButton
                        roles={USER_MANAGEMENT_ROLES}
                        type="primary"
                        icon={<PlusOutlined />}
                        onClick={showContactPersonCreationModal}
                    >
                        {t('addButton')}
                    </GuardedButton>
                }
            />
            {contactPersonCreationModal}
        </>
    );
};
