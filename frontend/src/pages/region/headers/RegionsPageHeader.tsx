import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { useRegionCreationModal } from 'features/domain/region';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

export const RegionsPageHeader: React.FC = () => {
    const { t } = useTranslation();
    const ns = 'region.page.root.header';

    const { modal: regionCreationModal, show: showRegionCreationModal } =
        useRegionCreationModal();

    return (
        <>
            <PageHeader
                title={t(`${ns}.title`)}
                path
                extra={
                    <Space size="middle">
                        <GuardedButton
                            roles={['ROLE_ADMIN', 'ROLE_SERVICE_MANAGER']}
                            type="primary"
                            icon={<PlusOutlined />}
                            onClick={showRegionCreationModal}
                        >
                            {t(`${ns}.addButton`)}
                        </GuardedButton>
                    </Space>
                }
            />
            {regionCreationModal}
        </>
    );
};
