import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';

import { GuardedConfirmationButton } from 'components/buttons';

import { ignoreRequestError } from 'features/errors';

import { CompanyDto, useCompanyDeleteMutation } from 'features/domain/company';
import { COMPANY_MANAGEMENT_ROLES } from 'features/domain/user';

interface CompanyDeleteButtonProps {
    company: CompanyDto;
}

export const CompanyDeleteButton: React.FC<
    CompanyDeleteButtonProps & PropsWithChildren
> = ({ company, children }) => {
    const { notification } = App.useApp();
    const navigate = useNavigate();

    const { t } = useTranslation('company', { keyPrefix: 'action.delete' });
    const { mutateAsync: deleteCompany } = useCompanyDeleteMutation({
        errorTitle: () => t('error', { name: company.name }),
    });

    const onDelete = async () =>
        deleteCompany({ id: company.id })
            .then(() => {
                notification.success({
                    description: t('success', {
                        name: company.name,
                    }),
                });
            })
            .then(() => {
                navigate(PATHS.COMPANIES.ROOT, { replace: true });
            })
            .catch(ignoreRequestError);
    return (
        <GuardedConfirmationButton
            roles={COMPANY_MANAGEMENT_ROLES}
            icon={<DeleteOutlined />}
            hint="delete"
            danger
            title={t('confirmTitle', { name: company.name })}
            description={t('confirmDescription')}
            onConfirm={onDelete}
            disabled={company.deleted}
        >
            {children}
        </GuardedConfirmationButton>
    );
};
