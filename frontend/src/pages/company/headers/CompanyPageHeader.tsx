import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import {
    CompanyDeleteButton,
    CompanyDto,
    useCompanyUpdateModal,
} from 'features/domain/company';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

interface CompanyPageHeaderProps {
    company: CompanyDto;
}

export const CompanyPageHeader: React.FC<CompanyPageHeaderProps> = ({
    company,
}) => {
    const { t } = useTranslation();
    const ns = 'company.page.detail.header';

    const { modal: companyUpdateModal, show: showCompanyUpdateModal } =
        useCompanyUpdateModal({ company });

    return (
        <>
            <PageHeader
                title={company.name}
                path
                pathTitle={company.name}
                extra={
                    <Space size="middle">
                        <GuardedButton
                            roles={['ROLE_ADMIN', 'ROLE_SERVICE_MANAGER']}
                            icon={<EditOutlined />}
                            onClick={showCompanyUpdateModal}
                        >
                            {t(`${ns}.editButton`)}
                        </GuardedButton>
                        <CompanyDeleteButton company={company}>
                            {t(`${ns}.deleteButton`)}
                        </CompanyDeleteButton>
                    </Space>
                }
            />
            {companyUpdateModal}
        </>
    );
};
