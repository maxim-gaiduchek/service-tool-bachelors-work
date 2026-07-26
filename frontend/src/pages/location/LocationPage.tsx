import React from 'react';

import { PATHS } from 'app/router';
import {
    LocationContactPeopleTable,
    useLocationQuery,
} from 'features/domain/location';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { StretchedFlex } from 'components/containers';
import { ErrorLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';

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

    const { t } = useTranslation();
    const ns = 'location.page.detail';

    if (!locationId) {
        return <Navigate to={PATHS.LOCATIONS.ROOT} />;
    }
    if (loading) {
        return <LoadingLayout />;
    }
    if (failureReason?.status === 404) {
        return <ErrorLayout error={404} title={t(`${ns}.notFound`)} />;
    }
    if (!location || isError) {
        return <ErrorLayout error={500} title={t(`${ns}.error`)} />;
    }
    return (
        <StretchedFlex vertical byWidth gap="large" style={{ padding: 24 }}>
            <DocumentTitle path={[location.name, t(`${ns}.title`)]} />
            <LocationPageHeader location={location} />
            <LocationDetailsContainer location={location} />
            <LocationContactPeopleTable location={location} />
        </StretchedFlex>
    );
};
