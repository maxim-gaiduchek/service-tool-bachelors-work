import React from 'react';

import { FileTextOutlined, HomeOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

import { CompanyLink } from 'features/domain/company';
import { ContractLink } from 'features/domain/contract';
import { TruckDto } from 'features/domain/truck';

interface TruckContractInfoCardPropsProps {
    truck: TruckDto;
}

export const TruckContractInfoCard: React.FC<
    TruckContractInfoCardPropsProps
> = ({ truck: { contract } }) => {
    const { t } = useTranslation('truck', {
        keyPrefix: 'page.detail.contract',
    });

    const items: InfoCardProps['listItems'] = [
        {
            icon: <FileTextOutlined />,
            title: `${t('contract')}:`,
            value: contract ? <ContractLink contract={contract} /> : '-',
        },
        {
            icon: <HomeOutlined />,
            title: `${t('company')}:`,
            value: contract ? <CompanyLink company={contract.company} /> : '-',
        },
    ];

    return (
        <InfoCard
            title={t('title')}
            icon={<FileTextOutlined />}
            listItems={items}
        />
    );
};
