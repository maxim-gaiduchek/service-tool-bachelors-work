import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

import {
    CompanyDeleteButton,
    CompanyDto,
    useCompanyUpdateModal,
} from 'features/domain/company';
import { COMPANY_MANAGEMENT_ROLES } from 'features/domain/user';

interface CompanyPageHeaderProps {
    company: CompanyDto;
}

export const CompanyPageHeader: React.FC<CompanyPageHeaderProps> = ({
    company,
}) => {
    const { t } = useTranslation('company', {
        keyPrefix: 'page.detail.header',
    });

    const { modal: companyUpdateModal, show: showCompanyUpdateModal } =
        useCompanyUpdateModal({ company });

    return (
        <>
            <PageHeader
                title={company.name}
                path
                pathTitle={company.name}
                extra={
                    <>
                        <GuardedButton
                            roles={COMPANY_MANAGEMENT_ROLES}
                            icon={<EditOutlined />}
                            onClick={showCompanyUpdateModal}
                        >
                            {t('editButton')}
                        </GuardedButton>
                        <CompanyDeleteButton company={company}>
                            {t('deleteButton')}
                        </CompanyDeleteButton>
                    </>
                }
            />
            {companyUpdateModal}
        </>
    );
};
