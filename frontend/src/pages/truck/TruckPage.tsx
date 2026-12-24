import React from 'react';

import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { ErrorLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';

import {
    TruckAttachmentsTable,
    TruckHistoryTable,
    useTruckQuery,
} from 'features/domain/truck';
import { formatUnitTitle } from 'features/domain/unit';
import { UnitDocumentsTable } from 'features/domain/unit/document';

import { TruckDetailsContainer } from './containers';
import { TruckPageHeader } from './headers';

export const TruckPage: React.FC = () => {
    const params = useParams<{ truckId: string }>();
    const truckId = params.truckId ? Number(params.truckId) : undefined;

    const {
        data: truck,
        isPending: loading,
        isError,
        failureReason,
    } = useTruckQuery(truckId);

    const { t } = useTranslation('truck', { keyPrefix: 'page.detail' });

    if (!truckId) {
        return <Navigate to={PATHS.TRUCKS.ROOT} replace />;
    }
    if (loading) {
        return <LoadingLayout />;
    }
    if (failureReason?.status === 404) {
        return <ErrorLayout error={404} title={t('notFound')} />;
    }
    if (!truck || isError) {
        return <ErrorLayout error={500} title={t('error')} />;
    }
    return (
        <>
            <DocumentTitle path={[formatUnitTitle(truck), t('title')]} />
            <TruckPageHeader truck={truck} />
            <TruckDetailsContainer truck={truck} />
            <TruckAttachmentsTable truck={truck} />
            <UnitDocumentsTable unit={truck} />
            <TruckHistoryTable truck={truck} />
        </>
    );
};
