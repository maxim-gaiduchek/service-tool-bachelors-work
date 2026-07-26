import { PATHS } from 'app/router';
import { buildUserName } from 'features/domain/user';
import { useWorkerQuery } from 'features/domain/worker';
import { useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { StretchedFlex } from 'components/containers';
import { ErrorLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';

import { WorkerDetailsContainer } from './containers';
import { WorkerPageHeader } from 'pages/worker/headers';
import React from 'react';

export const WorkerPage: React.FC = () => {
    const params = useParams<{ workerId?: string }>();
    const workerId = params.workerId ? Number(params.workerId) : undefined;

    const {
        data: worker,
        isLoading,
        isError,
        failureReason,
    } = useWorkerQuery(workerId);

    const { lang } = useLanguageConfig();
    const { t } = useTranslation();
    const ns = 'worker.page.detail';

    if (!workerId) {
        return <Navigate to={PATHS.SERVICE.WORKERS.ROOT} />;
    }
    if (isLoading) {
        return <LoadingLayout />;
    }
    if (failureReason?.status === 404) {
        return <ErrorLayout error={404} title={t(`${ns}.notFound`)} />;
    }
    if (!worker || isError) {
        return <ErrorLayout error={500} title={t(`${ns}.error`)} />;
    }
    return (
        <StretchedFlex vertical byWidth gap="large" style={{ padding: 24 }}>
            <DocumentTitle
                path={[buildUserName(worker, lang), t(`${ns}.title`)]}
            />
            <WorkerPageHeader worker={worker} />
            <WorkerDetailsContainer worker={worker} />
        </StretchedFlex>
    );
};
