import { CheckCircleOutlined, PlusOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import { useServiceRequestStatusCreationModal } from 'features/domain/service-request-status';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';

export const ServiceRequestStatusCreateButton = () => {
    const {
        modal: serviceRequestStatusCreateModal,
        show: showServiceRequestStatusCreateModal,
    } = useServiceRequestStatusCreationModal();

    const { t } = useTranslation();
    const ns = 'serviceRequest.page.general.root.serviceRequestStatus';

    const icon = (
        <Space>
            <PlusOutlined />
            <CheckCircleOutlined />
        </Space>
    );

    return (
        <>
            <GuardedButton
                roles={['ROLE_ADMIN']}
                icon={icon}
                onClick={showServiceRequestStatusCreateModal}
                type="primary"
            >
                {t(`${ns}.addButton`)}
            </GuardedButton>
            {serviceRequestStatusCreateModal}
        </>
    );
};
