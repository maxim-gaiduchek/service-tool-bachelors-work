import React from 'react';

import {
    CheckCircleOutlined,
    EditOutlined,
    EnvironmentOutlined,
    FileTextOutlined,
    FormOutlined,
    InfoCircleOutlined,
} from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';
import { DeletedStatus } from 'components/text';

import { CompanyDto } from 'features/domain/company';

interface CompanyGeneralInfoCardProps {
    company: CompanyDto;
}

export const CompanyGeneralInfoCard: React.FC<CompanyGeneralInfoCardProps> = ({
    company,
}) => {
    const { t } = useTranslation('company', {
        keyPrefix: 'page.detail.general',
    });

    const items: InfoCardProps['listItems'] = [
        {
            icon: <EditOutlined />,
            title: `${t('name')}:`,
            value: (
                <DeletedStatus deleted={company.deleted}>
                    {company.name}
                </DeletedStatus>
            ),
        },
        {
            icon: <FormOutlined />,
            title: `${t('registrationNumber')}:`,
            value: company.registrationNumber || '-',
        },
        {
            icon: <EnvironmentOutlined />,
            title: `${t('address')}:`,
            value: company.address || '-',
        },
        {
            icon: <FileTextOutlined />,
            title: `${t('description')}:`,
            value: company.description || '-',
        },
        {
            icon: <CheckCircleOutlined />,
            title: `${t('status')}:`,
            value: <DeletedStatus deleted={company.deleted} />,
        },
    ];

    return (
        <InfoCard
            title={t('title')}
            icon={<InfoCircleOutlined />}
            listItems={items}
        />
    );
};
