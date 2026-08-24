import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { ContractDto, useContractUpdateModal } from 'features/domain/contract';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

interface ContractPageHeaderProps {
    contract: ContractDto;
}

export const ContractPageHeader: React.FC<ContractPageHeaderProps> = ({
    contract,
}) => {
    const { t } = useTranslation('contract', {
        keyPrefix: 'page.detail.header',
    });

    const { modal: contractUpdateModal, show: showContractUpdateModal } =
        useContractUpdateModal({ contract });

    return (
        <PageHeader
            title={t('title', { id: contract.id })}
            path
            pathTitle={t('title', { id: contract.id })}
            extra={
                <Space size="middle">
                    <GuardedButton
                        roles={['ROLE_ADMIN', 'ROLE_SERVICE_MANAGER']}
                        icon={<EditOutlined />}
                        onClick={showContractUpdateModal}
                    >
                        {t('editButton')}
                    </GuardedButton>
                    {contractUpdateModal}
                </Space>
            }
        />
    );
};
