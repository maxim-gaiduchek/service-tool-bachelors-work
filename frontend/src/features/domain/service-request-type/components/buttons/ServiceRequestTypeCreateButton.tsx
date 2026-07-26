import { AppstoreOutlined, PlusOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { useServiceRequestTypeCreationModal } from 'features/domain/service-request-type';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';

export const ServiceRequestTypeCreateButton = () => {
    const {
        modal: serviceRequestTypeCreateModal,
        show: showServiceRequestTypeCreateModal,
    } = useServiceRequestTypeCreationModal();

    const { t } = useTranslation();
    const ns = 'serviceRequest.page.general.root.serviceRequestType';

    const icon = (
        <Space>
            <PlusOutlined />
            <AppstoreOutlined />
        </Space>
    );

    return (
        <>
            <GuardedButton
                roles={['ROLE_ADMIN']}
                icon={icon}
                onClick={showServiceRequestTypeCreateModal}
                type="primary"
            >
                {t(`${ns}.addButton`)}
            </GuardedButton>
            {serviceRequestTypeCreateModal}
        </>
    );
};
