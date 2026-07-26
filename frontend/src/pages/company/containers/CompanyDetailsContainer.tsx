import React from 'react';

import {
    CheckCircleOutlined,
    EditOutlined,
    EnvironmentOutlined,
    FileTextOutlined,
    InfoCircleOutlined,
} from '@ant-design/icons';
import { CompanyDto } from 'features/domain/company';
import { useTranslation } from 'react-i18next';

import { GridContainer, InfoCard, InfoCardProps } from 'components/containers';
import { DeletedStatus } from 'components/text';

interface CompanyDetailsContainerProps {
    company: CompanyDto;
}

export const CompanyDetailsContainer: React.FC<
    CompanyDetailsContainerProps
> = ({ company }) => {
    const { t } = useTranslation();
    const ns = 'company.page.detail.general';

    const items: InfoCardProps['listItems'] = [
        {
            icon: <EditOutlined />,
            title: `${t(`${ns}.name`)}:`,
            value: (
                <DeletedStatus deleted={company.deleted}>
                    {company.name}
                </DeletedStatus>
            ),
        },
        {
            icon: <EnvironmentOutlined />,
            title: `${t(`${ns}.address`)}:`,
            value: company.address || '-',
        },
        {
            icon: <FileTextOutlined />,
            title: `${t(`${ns}.description`)}:`,
            value: company.description || '-',
        },
        {
            icon: <CheckCircleOutlined />,
            title: `${t(`${ns}.status`)}:`,
            value: <DeletedStatus deleted={company.deleted} />,
        },
    ];

    return (
        <GridContainer
            rows={[
                {
                    key: 'main',
                    cols: [
                        {
                            key: 'info',
                            items: [
                                {
                                    key: 'detail-info',
                                    children: (
                                        <InfoCard
                                            title={t(`${ns}.title`)}
                                            icon={<InfoCircleOutlined />}
                                            listItems={items}
                                        />
                                    ),
                                },
                            ],
                        },
                    ],
                },
            ]}
        />
    );
};
