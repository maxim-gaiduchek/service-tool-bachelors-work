import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

import { ContractDto, useContractUpdateModal } from 'features/domain/contract';
import { COMPANY_MANAGEMENT_ROLES } from 'features/domain/user';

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
        <>
            <PageHeader
                title={t('title', { contractNumber: contract.contractNumber })}
                path
                pathTitle={t('title', {
                    contractNumber: contract.contractNumber,
                })}
                extra={
                    <GuardedButton
                        roles={COMPANY_MANAGEMENT_ROLES}
                        icon={<EditOutlined />}
                        onClick={showContractUpdateModal}
                    >
                        {t('editButton')}
                    </GuardedButton>
                }
            />
            {contractUpdateModal}
        </>
    );
};
