import React from 'react';

import { EditOutlined } from '@ant-design/icons';
import { Button, Space } from 'antd';
import {
    ServiceRequestTypeDeleteButton,
    ServiceRequestTypeDto,
    useServiceRequestTypeUpdateModal,
} from 'features/domain/service-request-type';

interface ServiceRequestTypeTableColumnsActionButtonsProps {
    serviceRequestType: ServiceRequestTypeDto;
}

export const ServiceRequestTypeTableColumnsActionButtons: React.FC<
    ServiceRequestTypeTableColumnsActionButtonsProps
> = ({ serviceRequestType }) => {
    const {
        modal: serviceRequestTypeUpdateModal,
        show: showServiceRequestTypeUpdateModal,
    } = useServiceRequestTypeUpdateModal({ serviceRequestType });

    return (
        <Space>
            <Button
                icon={<EditOutlined />}
                onClick={showServiceRequestTypeUpdateModal}
            />
            <ServiceRequestTypeDeleteButton
                serviceRequestType={serviceRequestType}
            />
            {serviceRequestTypeUpdateModal}
        </Space>
    );
};
