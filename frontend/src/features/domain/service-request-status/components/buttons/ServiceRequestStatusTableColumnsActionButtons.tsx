import React from 'react';

import { EditOutlined } from '@ant-design/icons';

import { GuardedButton } from 'components/buttons';
import { TableActions } from 'components/tables';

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
        <TableActions>
            <GuardedButton
                hint="edit"
                icon={<EditOutlined />}
                onClick={showServiceRequestStatusUpdateModal}
            />
            <ServiceRequestStatusDeleteButton
                serviceRequestStatus={serviceRequestStatus}
            />
            {serviceRequestStatusUpdateModal}
        </TableActions>
    );
};
