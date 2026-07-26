import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { useTranslation } from 'react-i18next';
import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';
import { useLanguageConfig } from 'features/lang';
import {
    ContactPersonDto,
    useContactPersonUpdateModal,
} from 'features/domain/contact-person';
import { buildUserName } from 'features/domain/user';

interface ContactPersonPageHeaderProps {
    contactPerson: ContactPersonDto;
}

export const ContactPersonPageHeader: React.FC<
    ContactPersonPageHeaderProps
> = ({ contactPerson }) => {
    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'contactPerson.page.detail.header';

    const {
        modal: contactPersonUpdateModal,
        show: showContactPersonUpdateModal,
    } = useContactPersonUpdateModal({ contactPerson });

    return (
        <>
            <PageHeader
                title={buildUserName(contactPerson, lang)}
                path
                pathTitle={buildUserName(contactPerson, lang)}
                extra={
                    <Space size="middle">
                        <GuardedButton
                            roles={['ROLE_ADMIN', 'ROLE_SERVICE_MANAGER']}
                            icon={<EditOutlined />}
                            onClick={showContactPersonUpdateModal}
                        >
                            {t(`${ns}.editButton`)}
                        </GuardedButton>
                    </Space>
                }
            />
            {contactPersonUpdateModal}
        </>
    );
};
