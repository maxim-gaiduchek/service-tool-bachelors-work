import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

import { useContractCreationModal } from 'features/domain/contract';
import { COMPANY_MANAGEMENT_ROLES } from 'features/domain/user';

export const ContractsPageHeader: React.FC = () => {
    const { t } = useTranslation('contract', { keyPrefix: 'page.root.header' });

    const { modal: contractCreationModal, show: showContractCreationModal } =
        useContractCreationModal();

    return (
        <>
            <PageHeader
                title={t(`title`)}
                path
                extra={
                    <GuardedButton
                        roles={COMPANY_MANAGEMENT_ROLES}
                        type="primary"
                        icon={<PlusOutlined />}
                        onClick={showContractCreationModal}
                    >
                        {t(`addButton`)}
                    </GuardedButton>
                }
            />
            {contractCreationModal}
        </>
    );
};
