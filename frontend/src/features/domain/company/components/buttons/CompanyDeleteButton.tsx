import React, { PropsWithChildren } from 'react';

import { DeleteOutlined } from '@ant-design/icons';
import { App } from 'antd';
import { PATHS } from 'app/router';
import { CompanyDto, useCompanyDeleteMutation } from 'features/domain/company';
import { useTranslation } from 'react-i18next';
import { useNavigate } from 'react-router-dom';

import { GuardedConfirmationButton } from 'components/buttons';

interface CompanyDeleteButtonProps {
    company: CompanyDto;
}

export const CompanyDeleteButton: React.FC<
    CompanyDeleteButtonProps & PropsWithChildren
> = ({ company, children }) => {
    const { mutateAsync: deleteCompany } = useCompanyDeleteMutation();
    const { notification } = App.useApp();
    const navigate = useNavigate();

    const { t } = useTranslation();
    const ns = 'company.action.delete';

    const onDelete = async () =>
        deleteCompany({ id: company.id })
            .then(() => {
                notification.success({
                    description: t(`${ns}.success`, {
                        name: company.name,
                    }),
                });
            })
            .then(() => {
                navigate(PATHS.COMPANIES.ROOT);
            })
            .catch(() => {
                notification.error({
                    description: t(`${ns}.error`, { name: company.name }),
                });
            });
    return (
        <GuardedConfirmationButton
            roles={['ROLE_ADMIN', 'ROLE_SERVICE_MANAGER']}
            icon={<DeleteOutlined />}
            danger
            title={t(`${ns}.confirmTitle`, { name: company.name })}
            description={t(`${ns}.confirmDescription`)}
            onConfirm={onDelete}
            disabled={company.deleted}
        >
            {children}
        </GuardedConfirmationButton>
    );
};
