import { PATHS } from 'app/router';
import {
    RegionLocationsTable,
    RegionServiceCoordinatorsList,
    RegionServiceManagersList,
    useRegionQuery,
} from 'features/domain/region';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { StretchedFlex } from 'components/containers';
import { ErrorLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';

import { RegionDetailsContainer } from './containers';
import { RegionPageHeader } from './headers';

export const RegionPage = () => {
    const params = useParams<{ regionId: string }>();
    const regionId = params.regionId ? Number(params.regionId) : undefined;

    const {
        data: region,
        isPending: loading,
        isError,
        failureReason,
    } = useRegionQuery(regionId);

    const { t } = useTranslation();
    const ns = 'region.page.detail';

    if (!regionId) {
        return <Navigate to={PATHS.REGIONS.ROOT} />;
    }
    if (loading) {
        return <LoadingLayout />;
    }
    if (failureReason?.status === 404) {
        return <ErrorLayout error={404} title={t(`${ns}.notFound`)} />;
    }
    if (!region || isError) {
        return <ErrorLayout error={500} title={t(`${ns}.error`)} />;
    }
    return (
        <StretchedFlex vertical byWidth gap="large" style={{ padding: 24 }}>
            <DocumentTitle path={[region.name, t(`${ns}.title`)]} />
            <RegionPageHeader region={region} />
            <RegionDetailsContainer region={region} />
            <RegionServiceCoordinatorsList region={region} />
            <RegionServiceManagersList region={region} />
            <RegionLocationsTable region={region} />
        </StretchedFlex>
    );
};
