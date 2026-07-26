import React from 'react';

import { PATHS } from 'app/router';
import { useUnitQuery } from 'features/domain/unit';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { ErrorLayout, LoadingLayout } from 'components/layout';

export const UnitPage: React.FC = () => {
    const params = useParams<{ unitId: string }>();
    const unitId = params.unitId ? Number(params.unitId) : undefined;

    const {
        data: unit,
        isPending: loading,
        isError,
        failureReason,
    } = useUnitQuery(unitId);

    const { t } = useTranslation();
    const ns = 'unit.page.detail';

    if (!unitId) {
        return <Navigate to={PATHS.FORKLIFTS.ROOT} />;
    }
    if (loading) {
        return <LoadingLayout />;
    }
    if (failureReason?.status === 404) {
        return <ErrorLayout error={404} title={t(`${ns}.notFound`)} />;
    }
    if (!unit || isError) {
        return <ErrorLayout error={500} title={t(`${ns}.error`)} />;
    }
    if (unit.type === 'FORKLIFT') {
        return <Navigate to={PATHS.FORKLIFTS.DETAIL(unit.id)} />;
    }
    return <Navigate to={PATHS.FORKLIFTS.ATTACHMENTS.DETAIL(unit.id)} />;
};
