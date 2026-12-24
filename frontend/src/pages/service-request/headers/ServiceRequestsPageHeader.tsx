import React from 'react';

import { PlusOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

import { useServiceRequestCreationModal } from 'features/domain/service-request';
import { SERVICE_REQUEST_CREATION_ROLES } from 'features/domain/user';

export const ServiceRequestsPageHeader: React.FC = () => {
    const { t } = useTranslation('serviceRequest', {
        keyPrefix: 'page.root.header',
    });

    const {
        modal: serviceRequestCreationModal,
        show: showServiceRequestCreationModal,
    } = useServiceRequestCreationModal();

    return (
        <>
            <PageHeader
                title={t('title')}
                path
                extra={
                    <GuardedButton
                            roles={SERVICE_REQUEST_CREATION_ROLES}
                            type="primary"
                            icon={<PlusOutlined />}
                            onClick={showServiceRequestCreationModal}
                        >
                            {t('addButton')}
                        </GuardedButton>
                }
            />
            {serviceRequestCreationModal}
        </>
    );
};
