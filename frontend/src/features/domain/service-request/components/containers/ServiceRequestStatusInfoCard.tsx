import React from 'react';

import {
    CheckCircleOutlined,
    FileTextOutlined,
    FlagOutlined,
} from '@ant-design/icons';
import { App } from 'antd';
import { useTranslation } from 'react-i18next';

import { hasAccess } from 'components/buttons';
import { InfoCard, InfoCardProps } from 'components/containers';

import { useUser } from 'features/auth';
import { ignoreRequestError } from 'features/errors';

import {
    ServiceRequestDto,
    useServiceRequestUpdateStatusMutation,
} from 'features/domain/service-request';
import {
    CLOSED_SERVICE_REQUEST_STATUS_GROUPS,
    ServiceRequestStatusSelect,
} from 'features/domain/service-request-status';
import { SERVICE_REQUEST_PROCESSING_ROLES } from 'features/domain/user';

interface ServiceRequestStatusInfoCardProps {
    serviceRequest: ServiceRequestDto;
}

export const ServiceRequestStatusInfoCard: React.FC<
    ServiceRequestStatusInfoCardProps
> = ({ serviceRequest }) => {
    const { t } = useTranslation('serviceRequest', {
        keyPrefix: 'page.detail.status',
    });
    const { notification } = App.useApp();
    const { user } = useUser();
    const canUpdateStatus = hasAccess(user, SERVICE_REQUEST_PROCESSING_ROLES);

    const {
        mutateAsync: updateServiceRequestStatus,
        isPending: isUpdatingServiceRequestStatus,
    } = useServiceRequestUpdateStatusMutation({
        errorTitle: () => t('updateStatus.error'),
    });

    const onStatusUpdate = (value: number) => {
        updateServiceRequestStatus({
            id: serviceRequest.id,
            entity: { requestStatus: { id: value } },
        })
            .then(() => {
                notification.success({
                    description: t('updateStatus.success'),
                });
            })
            .catch(ignoreRequestError);
    };

    const requestClosed = CLOSED_SERVICE_REQUEST_STATUS_GROUPS.includes(
        serviceRequest.requestStatus.statusGroup,
    );

    const items: InfoCardProps['listItems'] = [
        {
            icon: <CheckCircleOutlined />,
            title: `${t('requestStatus')}:`,
            value: (
                <ServiceRequestStatusSelect
                    value={serviceRequest.requestStatus.id}
                    prefix={undefined}
                    inline
                    groups={
                        requestClosed
                            ? [serviceRequest.requestStatus.statusGroup]
                            : ['PENDING', 'IN_PROGRESS', 'POSTPONED']
                    }
                    disabled={requestClosed || !canUpdateStatus}
                    loading={isUpdatingServiceRequestStatus}
                    onSelect={onStatusUpdate}
                />
            ),
        },
        ...(requestClosed
            ? [
                  {
                      icon: <FileTextOutlined />,
                      title: `${t('resultComment')}:`,
                      value: serviceRequest.resultComment || '-',
                  },
              ]
            : []),
    ];

    return (
        <InfoCard
            title={t('title')}
            icon={<FlagOutlined />}
            listItems={items}
        />
    );
};
