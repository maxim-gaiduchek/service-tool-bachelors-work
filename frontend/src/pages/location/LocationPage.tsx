import React from 'react';

import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { ErrorLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';

import {
    LocationContactPeopleTable,
    LocationHistoryTable,
    useLocationQuery,
} from 'features/domain/location';

import { LocationDetailsContainer } from './containers';
import { LocationPageHeader } from './headers';

export const LocationPage: React.FC = () => {
    const params = useParams<{ locationId: string }>();
    const locationId = params.locationId
        ? Number(params.locationId)
        : undefined;

    const {
        data: location,
        isPending: loading,
        isError,
        failureReason,
    } = useLocationQuery(locationId);

    const { t } = useTranslation('location', { keyPrefix: 'page.detail' });

    if (!locationId) {
        return <Navigate to={PATHS.LOCATIONS.ROOT} replace />;
    }
    if (loading) {
        return <LoadingLayout />;
    }
    if (failureReason?.status === 404) {
        return <ErrorLayout error={404} title={t('notFound')} />;
    }
    if (!location || isError) {
        return <ErrorLayout error={500} title={t('error')} />;
    }
    return (
        <>
            <DocumentTitle path={[location.name, t('title')]} />
            <LocationPageHeader location={location} />
            <LocationDetailsContainer location={location} />
            <LocationContactPeopleTable location={location} />
            <LocationHistoryTable location={location} />
        </>
    );
};
