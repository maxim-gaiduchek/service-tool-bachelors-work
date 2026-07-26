import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { useCompanyCreationModal } from 'features/domain/company';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

export const CompaniesPageHeader: React.FC = () => {
    const { t } = useTranslation();
    const ns = 'company.page.root.header';

    const { modal: companyCreationModal, show: showCompanyCreationModal } =
        useCompanyCreationModal();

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
                            onClick={showCompanyCreationModal}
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
