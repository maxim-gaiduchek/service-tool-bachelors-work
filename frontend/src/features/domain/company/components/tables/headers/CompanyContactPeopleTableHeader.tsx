import React from 'react';

import { ContactsOutlined, PlusOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { SectionHeader } from 'components/text';

import { CompanyDto } from 'features/domain/company';
import { useContactPersonCreationModal } from 'features/domain/contact-person';
import { USER_MANAGEMENT_ROLES } from 'features/domain/user';

interface CompanyContactPeopleTableHeaderProps {
    company: CompanyDto;
}

export const CompanyContactPeopleTableHeader: React.FC<
    CompanyContactPeopleTableHeaderProps
> = ({ company }) => {
    const { t } = useTranslation('company', {
        keyPrefix: 'page.detail.contactPerson.table.header',
    });

    const {
        modal: contactPersonCreationModal,
        show: showContactPersonCreationModal,
    } = useContactPersonCreationModal({ defaultCompany: company });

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
