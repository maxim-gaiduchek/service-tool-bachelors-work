import React from 'react';

import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { ErrorLayout, LoadingLayout } from 'components/layout';

import { useUnitQuery } from 'features/domain/unit';

export const UnitPage: React.FC = () => {
    const params = useParams<{ unitId: string }>();
    const unitId = params.unitId ? Number(params.unitId) : undefined;

    const {
        data: unit,
        isPending: loading,
        isError,
        failureReason,
    } = useUnitQuery(unitId);

    const { t } = useTranslation('unit', { keyPrefix: 'page.detail' });

    if (!unitId) {
        return <Navigate to={PATHS.TRUCKS.ROOT} replace />;
    }
    if (loading) {
        return <LoadingLayout />;
    }
    if (failureReason?.status === 404) {
        return <ErrorLayout error={404} title={t('notFound')} />;
    }
    if (!unit || isError) {
        return <ErrorLayout error={500} title={t('error')} />;
    }
    if (unit.type === 'TRUCK') {
        return <Navigate to={PATHS.TRUCKS.DETAIL(unit.id)} replace />;
    }
    return <Navigate to={PATHS.TRUCKS.ATTACHMENTS.DETAIL(unit.id)} replace />;
};
