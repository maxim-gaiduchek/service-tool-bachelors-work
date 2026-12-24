import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

import { useCompanyCreationModal } from 'features/domain/company';
import { COMPANY_MANAGEMENT_ROLES } from 'features/domain/user';

export const CompaniesPageHeader: React.FC = () => {
    const { t } = useTranslation('company', { keyPrefix: 'page.root.header' });

    const { modal: companyCreationModal, show: showCompanyCreationModal } =
        useCompanyCreationModal();

    return (
        <>
            <PageHeader
                title={t('title')}
                path
                extra={
                    <GuardedButton
                            roles={COMPANY_MANAGEMENT_ROLES}
                            type="primary"
                            icon={<PlusOutlined />}
                            onClick={showCompanyCreationModal}
                        >
                            {t('addButton')}
                        </GuardedButton>
                }
            />
            {companyCreationModal}
        </>
    );
};
