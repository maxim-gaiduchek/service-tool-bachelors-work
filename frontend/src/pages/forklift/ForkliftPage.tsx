import React from 'react';

import { PATHS } from 'app/router';
import {
    ForkliftAttachmentsTable,
    ForkliftHistoryTable,
    useForkliftQuery,
} from 'features/domain/forklift';
import { UnitDocumentsTable } from 'features/domain/unit/document';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { StretchedFlex } from 'components/containers';
import { ErrorLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';
import { ForkliftDetailsContainer } from 'pages/forklift/containers';

import { ForkliftPageHeader } from './headers';

export const ForkliftPage: React.FC = () => {
    const params = useParams<{ forkliftId: string }>();
    const forkliftId = params.forkliftId
        ? Number(params.forkliftId)
        : undefined;

    const {
        data: forklift,
        isPending: loading,
        isError,
        failureReason,
    } = useForkliftQuery(forkliftId);

    const { t } = useTranslation();
    const ns = 'forklift.page.detail';

    if (!forkliftId) {
        return <Navigate to={PATHS.FORKLIFTS.ROOT} />;
    }
    if (loading) {
        return <LoadingLayout />;
    }
    if (failureReason?.status === 404) {
        return <ErrorLayout error={404} title={t(`${ns}.notFound`)} />;
    }
    if (!forklift || isError) {
        return <ErrorLayout error={500} title={t(`${ns}.error`)} />;
    }
    return (
        <StretchedFlex vertical byWidth gap="large" style={{ padding: 24 }}>
            <DocumentTitle
                path={[
                    `${forklift.model} #${forklift.serialNumber}`,
                    t(`${ns}.title`),
                ]}
            />
            <ForkliftPageHeader forklift={forklift} />
            <ForkliftDetailsContainer forklift={forklift} />
            <ForkliftAttachmentsTable forklift={forklift} />
            <UnitDocumentsTable unit={forklift} />
            <ForkliftHistoryTable forklift={forklift} />
        </StretchedFlex>
    );
};
