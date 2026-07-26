import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { useServiceRequestCreationModal } from 'features/domain/service-request';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

export const ServiceRequestsPageHeader: React.FC = () => {
    const { t } = useTranslation();
    const ns = 'serviceRequest.page.root.header';

    const {
        modal: serviceRequestCreationModal,
        show: showServiceRequestCreationModal,
    } = useServiceRequestCreationModal();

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
                                'ROLE_COMPANY_CONTACT_PERSON',
                            ]}
                            type="primary"
                            icon={<PlusOutlined />}
                            onClick={showServiceRequestCreationModal}
                        >
                            {t(`${ns}.addButton`)}
                        </GuardedButton>
                    </Space>
                }
            />
            {serviceRequestCreationModal}
        </>
    );
};
