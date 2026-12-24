import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

import { useContactPersonCreationModal } from 'features/domain/contact-person';
import { USER_MANAGEMENT_ROLES } from 'features/domain/user';

export const ContactPeoplePageHeader: React.FC = () => {
    const { t } = useTranslation('contactPerson', {
        keyPrefix: 'page.root.header',
    });

    const {
        modal: companyCreationModal,
        show: showContactPersonCreationModal,
    } = useContactPersonCreationModal();

    return (
        <>
            <PageHeader
                title={t('title')}
                path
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
            {companyCreationModal}
        </>
    );
};
