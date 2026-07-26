import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import {
    ServiceRequestDto,
    useServiceRequestUpdateModal,
} from 'features/domain/service-request';

import { GuardedButton } from 'components/buttons';

interface ServiceRequestTableColumnsActionButtonsProps {
    serviceRequest: ServiceRequestDto;
}

export const ServiceRequestTableColumnsActionButtons: React.FC<
    ServiceRequestTableColumnsActionButtonsProps
> = ({ serviceRequest }) => {
    const {
        modal: serviceRequestUpdateModal,
        show: showServiceRequestUpdateModal,
    } = useServiceRequestUpdateModal({ serviceRequest });

    return (
        <Space style={{ margin: 10 }}>
            <GuardedButton
                roles={['ROLE_ADMIN', 'ROLE_SERVICE_COORDINATOR']}
                icon={<EditOutlined />}
                onClick={showServiceRequestUpdateModal}
            />
            {serviceRequestUpdateModal}
        </Space>
    );
};
