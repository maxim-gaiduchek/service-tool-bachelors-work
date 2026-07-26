import React from 'react';

import {
    CheckCircleOutlined,
    FileTextOutlined,
    FlagOutlined,
} from '@ant-design/icons';
import { App } from 'antd';
import {
    ServiceRequestDto,
    useServiceRequestUpdateStatusMutation,
} from 'features/domain/service-request';
import {
    CLOSED_SERVICE_REQUEST_STATUS_GROUPS,
    ServiceRequestStatusSelect,
} from 'features/domain/service-request-status';
import { useTranslation } from 'react-i18next';

import { InfoCard, InfoCardProps } from 'components/containers';

interface ServiceRequestStatusInfoCardProps {
    serviceRequest: ServiceRequestDto;
}

export const ServiceRequestStatusInfoCard: React.FC<
    ServiceRequestStatusInfoCardProps
> = ({ serviceRequest }) => {
    const { t } = useTranslation();
    const ns = 'serviceRequest.page.detail.status';
    const { notification } = App.useApp();

    const {
        mutateAsync: updateServiceRequestStatus,
        isPending: isUpdatingServiceRequestStatus,
    } = useServiceRequestUpdateStatusMutation();

    const onStatusUpdate = (value: number) => {
        updateServiceRequestStatus({
            id: serviceRequest.id,
            entity: { requestStatus: { id: value } },
        })
            .then(() => {
                notification.success({
                    description: t(`${ns}.updateStatus.success`),
                });
            })
            .catch(() => {
                notification.error({
                    description: t(`${ns}.updateStatus.error`),
                });
            });
    };

    const requestClosed = CLOSED_SERVICE_REQUEST_STATUS_GROUPS.includes(
        serviceRequest.requestStatus.statusGroup,
    );

    const items: InfoCardProps['listItems'] = [
        {
            icon: <CheckCircleOutlined />,
            title: `${t(`${ns}.requestStatus`)}:`,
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
                    disabled={requestClosed}
                    loading={isUpdatingServiceRequestStatus}
                    onSelect={onStatusUpdate}
                />
            ),
        },
        ...(requestClosed
            ? [
                  {
                      icon: <FileTextOutlined />,
                      title: `${t(`${ns}.resultComment`)}:`,
                      value: serviceRequest.resultComment || '-',
                  },
              ]
            : []),
    ];

    return (
        <InfoCard
            title={t(`${ns}.title`)}
            icon={<FlagOutlined />}
            listItems={items}
        />
    );
};
