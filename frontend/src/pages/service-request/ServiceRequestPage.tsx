import React from 'react';

import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { ErrorLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';

import {
    ServiceRequestAttachmentsTable,
    ServiceRequestHistoryTable,
    ServiceRequestTrucksTable,
    useServiceRequestQuery,
} from 'features/domain/service-request';

import { ServiceRequestDetailsContainer } from './containers';
import { ServiceRequestPageHeader } from './headers';

export const ServiceRequestPage: React.FC = () => {
    const params = useParams<{ serviceRequestId: string }>();
    const serviceRequestId = params.serviceRequestId
        ? Number(params.serviceRequestId)
        : undefined;

    const {
        data: serviceRequest,
        isPending: loading,
        isError,
        failureReason,
    } = useServiceRequestQuery(serviceRequestId);

    const { t } = useTranslation('serviceRequest', {
        keyPrefix: 'page.detail',
    });

    if (!serviceRequestId) {
        return <Navigate to={PATHS.SERVICE.REQUESTS.ROOT} replace />;
    }
    if (loading) {
        return <LoadingLayout />;
    }
    if (failureReason?.status === 404) {
        return <ErrorLayout error={404} title={t('notFound')} />;
    }
    if (!serviceRequest || isError) {
        return <ErrorLayout error={500} title={t('error')} />;
    }
    return (
        <>
            <DocumentTitle
                path={[
                    t('header.titleWithId', { id: serviceRequest.id }),
                    t('header.title'),
                ]}
            />
            <ServiceRequestPageHeader serviceRequest={serviceRequest} />
            <ServiceRequestDetailsContainer serviceRequest={serviceRequest} />
            <ServiceRequestTrucksTable serviceRequest={serviceRequest} />
            <ServiceRequestAttachmentsTable serviceRequest={serviceRequest} />
            <ServiceRequestHistoryTable serviceRequest={serviceRequest} />
        </>
    );
};
