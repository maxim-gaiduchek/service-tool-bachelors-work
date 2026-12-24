import React from 'react';

import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import { Navigate, useParams } from 'react-router-dom';

import { ErrorLayout, LoadingLayout } from 'components/layout';
import { DocumentTitle } from 'components/meta';
import { AttachmentDetailsContainer } from 'pages/attachment/containers';
import { AttachmentPageHeader } from 'pages/attachment/headers';

import {
    AttachmentHistoryTable,
    useAttachmentQuery,
} from 'features/domain/attachment';
import { formatUnitTitle } from 'features/domain/unit';
import { UnitDocumentsTable } from 'features/domain/unit/document';

export const AttachmentPage: React.FC = () => {
    const params = useParams<{ attachmentId: string }>();
    const attachmentId = params.attachmentId
        ? Number(params.attachmentId)
        : undefined;

    const {
        data: attachment,
        isPending: loading,
        isError,
        failureReason,
    } = useAttachmentQuery(attachmentId);

    const { t } = useTranslation('attachment', { keyPrefix: 'page.detail' });

    if (!attachmentId) {
        return <Navigate to={PATHS.TRUCKS.ATTACHMENTS.ROOT} replace />;
    }
    if (loading) {
        return <LoadingLayout />;
    }
    if (failureReason?.status === 404) {
        return <ErrorLayout error={404} title={t('notFound')} />;
    }
    if (!attachment || isError) {
        return <ErrorLayout error={500} title={t('error')} />;
    }
    return (
        <>
            <DocumentTitle path={[formatUnitTitle(attachment), t('title')]} />
            <AttachmentPageHeader attachment={attachment} />
            <AttachmentDetailsContainer attachment={attachment} />
            <UnitDocumentsTable unit={attachment} />
            <AttachmentHistoryTable attachment={attachment} />
        </>
    );
};
