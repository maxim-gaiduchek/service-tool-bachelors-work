import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { useLocationCreationModal } from 'features/domain/location';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

export const LocationsPageHeader: React.FC = () => {
    const { t } = useTranslation();
    const ns = 'location.page.root.header';

    const {
        modal: locationCreationModal,
        show: showLocationCreationModal,
    } = useLocationCreationModal();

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
                            onClick={showLocationCreationModal}
                        >
                            {t(`${ns}.addButton`)}
                        </GuardedButton>
                    </Space>
                }
            />
            {locationCreationModal}
        </>
    );
};
