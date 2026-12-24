import { CheckCircleOutlined, PlusOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';

import { useServiceRequestStatusCreationModal } from 'features/domain/service-request-status';
import { REFERENCE_DATA_MANAGEMENT_ROLES } from 'features/domain/user';

export const ServiceRequestStatusCreateButton = () => {
    const {
        modal: serviceRequestStatusCreateModal,
        show: showServiceRequestStatusCreateModal,
    } = useServiceRequestStatusCreationModal();

    const { t } = useTranslation('serviceRequest', {
        keyPrefix: 'page.general.root.serviceRequestStatus',
    });

    const icon = (
        <Space>
            <PlusOutlined />
            <CheckCircleOutlined />
        </Space>
    );

    return (
        <>
            <GuardedButton
                roles={REFERENCE_DATA_MANAGEMENT_ROLES}
                icon={icon}
                onClick={showServiceRequestStatusCreateModal}
                type="primary"
            >
                {t('addButton')}
            </GuardedButton>
            {serviceRequestStatusCreateModal}
        </>
    );
};
