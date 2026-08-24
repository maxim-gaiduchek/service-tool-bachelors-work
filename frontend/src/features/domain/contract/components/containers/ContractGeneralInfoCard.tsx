import React from 'react';

import {
    CalendarOutlined,
    FileTextOutlined,
    InfoCircleOutlined,
    ShopOutlined,
    TagsOutlined,
} from '@ant-design/icons';
import dayjs from 'features/dates';
import { CompanyLink } from 'features/domain/company';
import { ContractDto, UnitOwnershipTypeBadge } from 'features/domain/contract';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

interface ContractGeneralInfoCardProps {
    contract: ContractDto;
}

export const ContractGeneralInfoCard: React.FC<
    ContractGeneralInfoCardProps
> = ({
    contract: {
        company,
        ownershipType,
        contractStartDate,
        contractEndDate,
        description,
    },
}) => {
    const { t } = useTranslation('contract', {
        keyPrefix: 'page.detail.general',
    });

    const items: InfoCardProps['listItems'] = [
        {
            icon: <ShopOutlined />,
            title: `${t('company')}:`,
            value: <CompanyLink company={company} />,
        },
        {
            icon: <TagsOutlined />,
            title: `${t('ownershipType')}:`,
            value: <UnitOwnershipTypeBadge ownershipType={ownershipType} />,
        },
        {
            icon: <CalendarOutlined />,
            title: `${t('contractStartDate')}:`,
            value: dayjs(contractStartDate, 'YYYY-MM-DD').format('L'),
        },
        {
            icon: <CalendarOutlined />,
            title: `${t('contractEndDate')}:`,
            value: contractEndDate
                ? dayjs(contractEndDate, 'YYYY-MM-DD').format('L')
                : '-',
        },
        {
            icon: <FileTextOutlined />,
            title: `${t('description')}:`,
            value: description || '-',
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
