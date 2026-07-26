import React from 'react';

import { Space } from 'antd';
import { ServiceRequestStatusCreateButton } from 'features/domain/service-request-status';
import { ServiceRequestTypeCreateButton } from 'features/domain/service-request-type';
import { useTranslation } from 'react-i18next';

import { PageHeader } from 'components/text';

export const ServiceRequestGeneralDataPageHeader: React.FC = () => {
    const { t } = useTranslation();
    const ns = 'serviceRequest.page.general.root';

    return (
        <PageHeader
            title={t(`${ns}.title`)}
            path
            extra={
                <Space>
                    <ServiceRequestStatusCreateButton />
                    <ServiceRequestTypeCreateButton />
                </Space>
            }
        />
    );
};
