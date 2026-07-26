import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { useForkliftCreationModal } from 'features/domain/forklift';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

export const ForkliftsPageHeader: React.FC = () => {
    const { t } = useTranslation();
    const ns = 'forklift.page.root.header';

    const { modal: forkliftCreationModal, show: showForkliftCreationModal } =
        useForkliftCreationModal();

    return (
        <>
            <PageHeader
                title={t(`${ns}.title`)}
                path
                extra={
                    <Space size="middle">
                        <GuardedButton
                            roles={[
                                'ROLE_ADMIN',
                                'ROLE_SERVICE_MANAGER',
                                'ROLE_SERVICE_COORDINATOR',
                            ]}
                            type="primary"
                            icon={<PlusOutlined />}
                            onClick={showForkliftCreationModal}
                        >
                            {t(`${ns}.addButton`)}
                        </GuardedButton>
                    </Space>
                }
            />
            {forkliftCreationModal}
        </>
    );
};
