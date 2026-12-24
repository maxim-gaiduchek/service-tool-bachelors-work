import React from 'react';

import { useTranslation } from 'react-i18next';

import { AttachmentDto } from 'features/domain/attachment';
import { HistorySection, HistoryTable } from 'features/domain/history';
import { WORKER_ROLES } from 'features/domain/user';

import {
    useAttachmentChangeItemConfig,
    useAttachmentHistoryActionConfig,
} from './helpers';

interface AttachmentHistoryTableProps {
    attachment: AttachmentDto;
}

export const AttachmentHistoryTable: React.FC<AttachmentHistoryTableProps> = ({
    attachment,
}) => {
    const { t } = useTranslation();
    const ns = 'attachment:page.detail.history.table';

    const attachmentActionConfigs = useAttachmentHistoryActionConfig({ ns });
    const attachmentChangeItemConfigs = useAttachmentChangeItemConfig();

    return (
        <HistorySection title={t(`${ns}.header.title`)} roles={WORKER_ROLES}>
            <HistoryTable
                entityId={attachment.id}
                entityType="ATTACHMENT"
                actionConfigs={attachmentActionConfigs}
                changeItemConfigs={attachmentChangeItemConfigs}
                ns={ns}
            />
        </HistorySection>
    );
};
