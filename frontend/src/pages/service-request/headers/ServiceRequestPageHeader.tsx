import React from 'react';

import { EditOutlined, FileDoneOutlined } from '@ant-design/icons';
import { Space } from 'antd';
import {
    ServiceRequestDto,
    useServiceRequestCloseModal,
    useServiceRequestUpdateModal,
} from 'features/domain/service-request';
import { CLOSED_SERVICE_REQUEST_STATUS_GROUPS } from 'features/domain/service-request-status';
import { useTranslation } from 'react-i18next';

import { GuardedButton } from 'components/buttons';
import { PageHeader } from 'components/text';

interface ServiceRequestPageHeaderProps {
    serviceRequest: ServiceRequestDto;
}

export const ServiceRequestPageHeader: React.FC<
    ServiceRequestPageHeaderProps
> = ({ serviceRequest }) => {
    const { t } = useTranslation();
    const ns = 'serviceRequest.page.detail.header';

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
                title={`${t(`${ns}.title`)} #${serviceRequest.id}`}
                path
                pathTitle={`${t(`${ns}.title`)} #${serviceRequest.id}`}
                extra={
                    <Space size="middle">
                        <GuardedButton
                            roles={['ROLE_ADMIN', 'ROLE_SERVICE_COORDINATOR']}
                            icon={<EditOutlined />}
                            onClick={showServiceRequestUpdateModal}
                        >
                            {t(`${ns}.editButton`)}
                        </GuardedButton>
                        <GuardedButton
                            roles={['ROLE_ADMIN', 'ROLE_SERVICE_COORDINATOR']}
                            type="primary"
                            icon={<FileDoneOutlined />}
                            onClick={showServiceRequestCloseModal}
                            disabled={CLOSED_SERVICE_REQUEST_STATUS_GROUPS.includes(
                                serviceRequest.requestStatus.statusGroup,
                            )}
                        >
                            {t(`${ns}.closeRequestButton`)}
                        </GuardedButton>
                    </Space>
                }
            />
            {serviceRequestUpdateModal}
            {serviceRequestCloseModal}
        </>
    );
};
