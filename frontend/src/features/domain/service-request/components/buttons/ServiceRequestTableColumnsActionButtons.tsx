import React from 'react';

import { EditOutlined } from '@ant-design/icons';

import { GuardedButton } from 'components/buttons';
import { TableActions } from 'components/tables';

import {
    ServiceRequestDto,
    useServiceRequestUpdateModal,
} from 'features/domain/service-request';
import { SERVICE_REQUEST_PROCESSING_ROLES } from 'features/domain/user';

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
        <TableActions>
            <GuardedButton
                hint="edit"
                roles={SERVICE_REQUEST_PROCESSING_ROLES}
                icon={<EditOutlined />}
                onClick={showServiceRequestUpdateModal}
            />
            {serviceRequestUpdateModal}
        </TableActions>
    );
};
