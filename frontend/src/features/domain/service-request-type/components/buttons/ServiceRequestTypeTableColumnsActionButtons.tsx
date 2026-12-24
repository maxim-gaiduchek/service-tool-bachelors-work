import React from 'react';

import { EditOutlined } from '@ant-design/icons';

import { GuardedButton } from 'components/buttons';
import { TableActions } from 'components/tables';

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
        <TableActions>
            <GuardedButton
                hint="edit"
                icon={<EditOutlined />}
                onClick={showServiceRequestTypeUpdateModal}
            />
            <ServiceRequestTypeDeleteButton
                serviceRequestType={serviceRequestType}
            />
            {serviceRequestTypeUpdateModal}
        </TableActions>
    );
};
