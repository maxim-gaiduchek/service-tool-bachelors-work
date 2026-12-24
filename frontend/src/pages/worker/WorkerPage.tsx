import React from 'react';

import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { ErrorLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';
import { WorkerPageHeader } from 'pages/worker/headers';

import { useLanguageConfig } from 'features/lang';

import { buildUserName } from 'features/domain/user';
import { useWorkerQuery, WorkerHistoryTable } from 'features/domain/worker';

import { WorkerDetailsContainer } from './containers';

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
    const { t } = useTranslation('worker', { keyPrefix: 'page.detail' });

    if (!workerId) {
        return <Navigate to={PATHS.SERVICE.WORKERS.ROOT} replace />;
    }
    if (isLoading) {
        return <LoadingLayout />;
    }
    if (failureReason?.status === 404) {
        return <ErrorLayout error={404} title={t('notFound')} />;
    }
    if (!worker || isError) {
        return <ErrorLayout error={500} title={t('error')} />;
    }
    return (
        <>
            <DocumentTitle path={[buildUserName(worker, lang), t('title')]} />
            <WorkerPageHeader worker={worker} />
            <WorkerDetailsContainer worker={worker} />
            <WorkerHistoryTable worker={worker} />
        </>
    );
};
