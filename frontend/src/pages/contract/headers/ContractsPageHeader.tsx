import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { useContractCreationModal } from 'features/domain/contract';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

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
                    <Space size="middle">
                        <GuardedButton
                            roles={['ROLE_ADMIN', 'ROLE_SERVICE_MANAGER']}
                            type="primary"
                            icon={<PlusOutlined />}
                            onClick={showContractCreationModal}
                        >
                            {t(`addButton`)}
                        </GuardedButton>
                    </Space>
                }
            />
            {contractCreationModal}
        </>
    );
};
