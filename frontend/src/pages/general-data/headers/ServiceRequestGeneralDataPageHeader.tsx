import React from 'react';

import { useTranslation } from 'react-i18next';

import { PageHeader } from 'components/text';

import { ServiceRequestStatusCreateButton } from 'features/domain/service-request-status';
import { ServiceRequestTypeCreateButton } from 'features/domain/service-request-type';

export const ServiceRequestGeneralDataPageHeader: React.FC = () => {
    const { t } = useTranslation('serviceRequest', {
        keyPrefix: 'page.general.root',
    });

    return (
        <PageHeader
            title={t('title')}
            path
            extra={
                <>
                    <ServiceRequestStatusCreateButton />
                    <ServiceRequestTypeCreateButton />
                </>
            }
        />
    );
};
