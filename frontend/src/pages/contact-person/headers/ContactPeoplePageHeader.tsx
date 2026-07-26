import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { useContactPersonCreationModal } from 'features/domain/contact-person';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

export const ContactPeoplePageHeader: React.FC = () => {
    const { t } = useTranslation();
    const ns = 'contactPerson.page.root.header';

    const {
        modal: companyCreationModal,
        show: showContactPersonCreationModal,
    } = useContactPersonCreationModal();

    return (
        <>
            <PageHeader
                title={t(`${ns}.title`)}
                path
                extra={
                    <Space size="middle">
                        <GuardedButton
                            roles={['ROLE_ADMIN', 'ROLE_SERVICE_MANAGER']}
                            type="primary"
                            icon={<PlusOutlined />}
                            onClick={showContactPersonCreationModal}
                        >
                            {t(`${ns}.addButton`)}
                        </GuardedButton>
                    </Space>
                }
            />
            {companyCreationModal}
        </>
    );
};
