import React from 'react';

import { PATHS } from 'app/router';
import {
    ServiceRequestHistoryTable,
    ServiceRequestServiceRequestComponentsTable,
    ServiceRequestServiceRequestForkliftsTable,
    useServiceRequestQuery,
} from 'features/domain/service-request';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { StretchedFlex } from 'components/containers';
import { ErrorLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';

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

    const { t } = useTranslation();
    const ns = 'serviceRequest.page.detail';

    if (!serviceRequestId) {
        return <Navigate to={PATHS.SERVICE.REQUESTS.ROOT} />;
    }
    if (loading) {
        return <LoadingLayout />;
    }
    if (failureReason?.status === 404) {
        return <ErrorLayout error={404} title={t(`${ns}.notFound`)} />;
    }
    if (!serviceRequest || isError) {
        return <ErrorLayout error={500} title={t(`${ns}.error`)} />;
    }
    return (
        <StretchedFlex vertical byWidth gap="large" style={{ padding: 24 }}>
            <DocumentTitle
                path={[
                    `${t(`${ns}.header.title`)} #${serviceRequest.id}`,
                    t(`${ns}.header.title`),
                ]}
            />
            <ServiceRequestPageHeader serviceRequest={serviceRequest} />
            <ServiceRequestDetailsContainer serviceRequest={serviceRequest} />
            <ServiceRequestServiceRequestForkliftsTable
                serviceRequest={serviceRequest}
            />
            <ServiceRequestServiceRequestComponentsTable
                serviceRequest={serviceRequest}
            />
            <ServiceRequestHistoryTable serviceRequest={serviceRequest} />
        </StretchedFlex>
    );
};
