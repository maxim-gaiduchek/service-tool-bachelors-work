import React from 'react';

import { PATHS } from 'app/router';
import {
    ForkliftComponentHistoryTable,
    useForkliftComponentQuery,
} from 'features/domain/forklift-component';
import { UnitDocumentsTable } from 'features/domain/unit/document';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { StretchedFlex } from 'components/containers';
import { ErrorLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';

import { ForkliftComponentDetailsContainer } from './containers';
import { ForkliftComponentPageHeader } from './headers';

export const ForkliftComponentPage: React.FC = () => {
    const params = useParams<{ forkliftComponentId: string }>();
    const forkliftComponentId = params.forkliftComponentId
        ? Number(params.forkliftComponentId)
        : undefined;

    const {
        data: forkliftComponent,
        isPending: loading,
        isError,
        failureReason,
    } = useForkliftComponentQuery(forkliftComponentId);

    const { t } = useTranslation();
    const ns = 'forkliftComponent.page.detail';

    if (!forkliftComponentId) {
        return <Navigate to={PATHS.FORKLIFTS.ATTACHMENTS.ROOT} />;
    }
    if (loading) {
        return <LoadingLayout />;
    }
    if (failureReason?.status === 404) {
        return <ErrorLayout error={404} title={t(`${ns}.notFound`)} />;
    }
    if (!forkliftComponent || isError) {
        return <ErrorLayout error={500} title={t(`${ns}.error`)} />;
    }
    return (
        <StretchedFlex vertical byWidth gap="large" style={{ padding: 24 }}>
            <DocumentTitle
                path={[
                    `${forkliftComponent.model} #${forkliftComponent.serialNumber}`,
                    t(`${ns}.title`),
                ]}
            />
            <ForkliftComponentPageHeader
                forkliftComponent={forkliftComponent}
            />
            <ForkliftComponentDetailsContainer
                forkliftComponent={forkliftComponent}
            />
            <UnitDocumentsTable unit={forkliftComponent} />
            <ForkliftComponentHistoryTable
                forkliftComponent={forkliftComponent}
            />
        </StretchedFlex>
    );
};
