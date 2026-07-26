import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { Button, Space, Typography } from 'antd';
import { useTranslation } from 'react-i18next';

import { CompanyDto } from 'features/domain/company';
import { StretchedFlex } from 'components/containers';
import { useContactPersonCreationModal } from 'features/domain/contact-person';

interface CompanyContactPeopleTableHeaderProps {
    company: CompanyDto;
}

export const CompanyContactPeopleTableHeader: React.FC<
    CompanyContactPeopleTableHeaderProps
> = ({ company }) => {
    const { t } = useTranslation();
    const ns = 'company.page.detail.contactPerson.table.header';

    const {
        modal: contactPersonCreationModal,
        show: showContactPersonCreationModal,
    } = useContactPersonCreationModal({ defaultCompany: company });

    return (
        <StretchedFlex byWidth justify="space-between">
            <Typography.Title level={3}>{t(`${ns}.title`)}</Typography.Title>
            <Space size="middle">
                <Button
                    type="primary"
                    icon={<PlusOutlined />}
                    onClick={showContactPersonCreationModal}
                >
                    {t(`${ns}.addButton`)}
                </Button>
            </Space>
            {contactPersonCreationModal}
        </StretchedFlex>
    );
};
