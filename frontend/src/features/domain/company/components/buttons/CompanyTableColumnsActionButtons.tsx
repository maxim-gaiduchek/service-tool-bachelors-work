import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { CompanyDto, useCompanyUpdateModal } from 'features/domain/company';

import { GuardedButton } from 'components/buttons';

import { CompanyDeleteButton } from './CompanyDeleteButton';

interface CompanyTableColumnsActionButtonsProps {
    company: CompanyDto;
}

export const CompanyTableColumnsActionButtons: React.FC<
    CompanyTableColumnsActionButtonsProps
> = ({ company }) => {
    const { modal: companyUpdateModal, show: showCompanyUpdateModal } =
        useCompanyUpdateModal({ company });

    return (
        <Space style={{ margin: 10 }}>
            <GuardedButton
                roles={['ROLE_ADMIN', 'ROLE_SERVICE_MANAGER']}
                icon={<EditOutlined />}
                onClick={showCompanyUpdateModal}
            />
            <CompanyDeleteButton company={company} />
            {companyUpdateModal}
        </Space>
    );
};
