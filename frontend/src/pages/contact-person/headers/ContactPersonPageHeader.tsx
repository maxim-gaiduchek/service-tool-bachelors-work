import React from 'react';

import { DeleteOutlined, EditOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

import { useUser } from 'features/auth';
import { useLanguageConfig } from 'features/lang';

import {
    ContactPersonDto,
    useContactPersonDeleteModal,
    useContactPersonUpdateModal,
} from 'features/domain/contact-person';
import { buildUserName, USER_MANAGEMENT_ROLES } from 'features/domain/user';

interface ContactPersonPageHeaderProps {
    contactPerson: ContactPersonDto;
}

export const ContactPersonPageHeader: React.FC<
    ContactPersonPageHeaderProps
> = ({ contactPerson }) => {
    const { user } = useUser();
    const { lang } = useLanguageConfig();
    const { t } = useTranslation('contactPerson', {
        keyPrefix: 'page.detail.header',
    });

    const {
        modal: contactPersonUpdateModal,
        show: showContactPersonUpdateModal,
    } = useContactPersonUpdateModal({ contactPerson });
    const {
        modal: contactPersonDeleteModal,
        show: showContactPersonDeleteModal,
    } = useContactPersonDeleteModal({ contactPerson });

    const self = user?.id === contactPerson.id;

    return (
        <>
            <PageHeader
                title={buildUserName(contactPerson, lang)}
                path
                pathTitle={buildUserName(contactPerson, lang)}
                extra={
                    <>
                        <GuardedButton
                            roles={USER_MANAGEMENT_ROLES}
                            icon={<EditOutlined />}
                            onClick={showContactPersonUpdateModal}
                            disabled={contactPerson.deleted}
                        >
                            {t('editButton')}
                        </GuardedButton>
                        {!self && (
                            <GuardedButton
                                roles={USER_MANAGEMENT_ROLES}
                                icon={<DeleteOutlined />}
                                danger
                                onClick={showContactPersonDeleteModal}
                                disabled={contactPerson.deleted}
                            >
                                {t('deleteButton')}
                            </GuardedButton>
                        )}
                    </>
                }
            />
            {contactPersonUpdateModal}
            {contactPersonDeleteModal}
        </>
    );
};
