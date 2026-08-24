import React from 'react';

import { FileTextOutlined, HomeOutlined } from '@ant-design/icons';
import { CompanyLink } from 'features/domain/company';
import { ContractLink } from 'features/domain/contract';
import { ForkliftDto } from 'features/domain/forklift';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

interface ForkliftContractInfoCardPropsProps {
    forklift: ForkliftDto;
}

export const ForkliftContractInfoCard: React.FC<
    ForkliftContractInfoCardPropsProps
> = ({ forklift: { contract } }) => {
    const { t } = useTranslation('default', {
        keyPrefix: 'forklift.page.detail.contract',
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
