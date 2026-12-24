import { AppstoreOutlined, PlusOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';

import { useServiceRequestTypeCreationModal } from 'features/domain/service-request-type';
import { REFERENCE_DATA_MANAGEMENT_ROLES } from 'features/domain/user';

export const ServiceRequestTypeCreateButton = () => {
    const {
        modal: serviceRequestTypeCreateModal,
        show: showServiceRequestTypeCreateModal,
    } = useServiceRequestTypeCreationModal();

    const { t } = useTranslation('serviceRequest', {
        keyPrefix: 'page.general.root.serviceRequestType',
    });

    const icon = (
        <Space>
            <PlusOutlined />
            <AppstoreOutlined />
        </Space>
    );

    return (
        <>
            <GuardedButton
                roles={REFERENCE_DATA_MANAGEMENT_ROLES}
                icon={icon}
                onClick={showServiceRequestTypeCreateModal}
                type="primary"
            >
                {t('addButton')}
            </GuardedButton>
            {serviceRequestTypeCreateModal}
        </>
    );
};
