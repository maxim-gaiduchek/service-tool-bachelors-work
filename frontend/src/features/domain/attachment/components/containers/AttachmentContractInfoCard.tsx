import React from 'react';

import { FileTextOutlined, HomeOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

import { AttachmentDto } from 'features/domain/attachment';
import { CompanyLink } from 'features/domain/company';
import { ContractLink } from 'features/domain/contract';

interface AttachmentContractInfoCardPropsProps {
    attachment: AttachmentDto;
}

export const AttachmentContractInfoCard: React.FC<
    AttachmentContractInfoCardPropsProps
> = ({ attachment: { contract } }) => {
    const { t } = useTranslation('attachment', {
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
