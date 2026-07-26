import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Button, Space } from 'antd';
import {
    ServiceRequestStatusDeleteButton,
    ServiceRequestStatusDto,
    useServiceRequestStatusUpdateModal,
} from 'features/domain/service-request-status';

interface ServiceRequestStatusTableColumnsActionButtonsProps {
    serviceRequestStatus: ServiceRequestStatusDto;
}

export const ServiceRequestStatusTableColumnsActionButtons: React.FC<
    ServiceRequestStatusTableColumnsActionButtonsProps
> = ({ serviceRequestStatus }) => {
    const {
        modal: serviceRequestStatusUpdateModal,
        show: showServiceRequestStatusUpdateModal,
    } = useServiceRequestStatusUpdateModal({ serviceRequestStatus });

    return (
        <Space>
            <Button
                icon={<EditOutlined />}
                onClick={showServiceRequestStatusUpdateModal}
            />
            <ServiceRequestStatusDeleteButton
                serviceRequestStatus={serviceRequestStatus}
            />
            {serviceRequestStatusUpdateModal}
        </Space>
    );
};
