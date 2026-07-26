import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { useForkliftComponentCreationModal } from 'features/domain/forklift-component';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

export const ForkliftComponentsPageHeader: React.FC = () => {
    const { t } = useTranslation();
    const ns = 'forkliftComponent.page.root.header';

    const {
        modal: forkliftComponentCreationModal,
        show: showForkliftComponentCreationModal,
    } = useForkliftComponentCreationModal();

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
                            onClick={showForkliftComponentCreationModal}
                        >
                            {t(`${ns}.addButton`)}
                        </GuardedButton>
                    </Space>
                }
            />
            {forkliftComponentCreationModal}
        </>
    );
};
