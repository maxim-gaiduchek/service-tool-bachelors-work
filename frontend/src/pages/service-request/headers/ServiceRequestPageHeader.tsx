import React from 'react';

import { EditOutlined, FileDoneOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

import {
    ServiceRequestDto,
    useServiceRequestCloseModal,
    useServiceRequestUpdateModal,
} from 'features/domain/service-request';
import { CLOSED_SERVICE_REQUEST_STATUS_GROUPS } from 'features/domain/service-request-status';
import { SERVICE_REQUEST_PROCESSING_ROLES } from 'features/domain/user';

interface ServiceRequestPageHeaderProps {
    serviceRequest: ServiceRequestDto;
}

export const ServiceRequestPageHeader: React.FC<
    ServiceRequestPageHeaderProps
> = ({ serviceRequest }) => {
    const { t } = useTranslation('serviceRequest', {
        keyPrefix: 'page.detail.header',
    });

    const {
        modal: serviceRequestUpdateModal,
        show: showServiceRequestUpdateModal,
    } = useServiceRequestUpdateModal({ serviceRequest });

    const {
        modal: serviceRequestCloseModal,
        show: showServiceRequestCloseModal,
    } = useServiceRequestCloseModal({ serviceRequest });

    return (
        <>
            <PageHeader
                title={t('titleWithId', { id: serviceRequest.id })}
                path
                pathTitle={t('titleWithId', { id: serviceRequest.id })}
                extra={
                    <>
                        <GuardedButton
                            roles={SERVICE_REQUEST_PROCESSING_ROLES}
                            icon={<EditOutlined />}
                            onClick={showServiceRequestUpdateModal}
                        >
                            {t('editButton')}
                        </GuardedButton>
                        <GuardedButton
                            roles={SERVICE_REQUEST_PROCESSING_ROLES}
                            type="primary"
                            icon={<FileDoneOutlined />}
                            onClick={showServiceRequestCloseModal}
                            disabled={CLOSED_SERVICE_REQUEST_STATUS_GROUPS.includes(
                                serviceRequest.requestStatus.statusGroup,
                            )}
                        >
                            {t('closeRequestButton')}
                        </GuardedButton>
                    </>
                }
            />
            {serviceRequestUpdateModal}
            {serviceRequestCloseModal}
        </>
    );
};
