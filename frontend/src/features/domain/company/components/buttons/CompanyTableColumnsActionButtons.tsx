import React from 'react';

import { EditOutlined } from '@ant-design/icons';

import { GuardedButton } from 'components/buttons';
import { TableActions } from 'components/tables';

import { CompanyDto, useCompanyUpdateModal } from 'features/domain/company';
import { COMPANY_MANAGEMENT_ROLES } from 'features/domain/user';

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
        <TableActions>
            <GuardedButton
                hint="edit"
                roles={COMPANY_MANAGEMENT_ROLES}
                icon={<EditOutlined />}
                onClick={showCompanyUpdateModal}
            />
            <CompanyDeleteButton company={company} />
            {companyUpdateModal}
        </TableActions>
    );
};
