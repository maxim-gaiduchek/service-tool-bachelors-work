import React from 'react';

import { ReloadOutlined } from '@ant-design/icons';
import { Button, Progress } from 'antd';
import { useTranslation } from 'react-i18next';

import { useApp } from 'components/antd';

import type { UUID } from 'features/common';

import {
    canRetryMessageDocumentUpload,
    MessageDocumentUploadProgress,
    retryMessageDocumentUpload,
} from 'features/domain/message';

import styles from './MessageDocumentUploadStatus.module.scss';

interface MessageDocumentUploadStatusProps {
    temporaryId: UUID | undefined;
    progress: MessageDocumentUploadProgress;
    size: number;
}

export const MessageDocumentUploadStatus: React.FC<
    MessageDocumentUploadStatusProps
> = ({ temporaryId, progress, size }) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.input',
    });
    const { notification } = useApp();

    if (
        progress.status === 'error' &&
        canRetryMessageDocumentUpload(temporaryId)
    ) {
        return (
            <Button
                type="text"
                shape="circle"
                icon={<ReloadOutlined />}
                aria-label={t('retryUpload')}
                className={styles.retry}
                onClick={() =>
                    retryMessageDocumentUpload(temporaryId!).catch(() =>
                        notification.error({
                            key: `chat-document-upload-${temporaryId}`,
                            title: t('uploadError'),
                        }),
                    )
                }
            />
        );
    }
    return (
        <Progress
            type="circle"
            strokeColor="currentColor"
            percent={progress.percent}
            size={size}
            showInfo={false}
            status={progress.status === 'error' ? 'exception' : 'active'}
            className={styles.progress}
        />
    );
};
