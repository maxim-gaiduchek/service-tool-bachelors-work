import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { ErrorLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';

import {
    RegionHistoryTable,
    RegionLocationsTable,
    useRegionQuery,
} from 'features/domain/region';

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

    const { t } = useTranslation('region', { keyPrefix: 'page.detail' });

    if (!regionId) {
        return <Navigate to={PATHS.REGIONS.ROOT} replace />;
    }
    if (loading) {
        return <LoadingLayout />;
    }
    if (failureReason?.status === 404) {
        return <ErrorLayout error={404} title={t('notFound')} />;
    }
    if (!region || isError) {
        return <ErrorLayout error={500} title={t('error')} />;
    }
    return (
        <>
            <DocumentTitle path={[region.name, t('title')]} />
            <RegionPageHeader region={region} />
            <RegionDetailsContainer region={region} />
            <RegionLocationsTable region={region} />
            <RegionHistoryTable region={region} />
        </>
    );
};
