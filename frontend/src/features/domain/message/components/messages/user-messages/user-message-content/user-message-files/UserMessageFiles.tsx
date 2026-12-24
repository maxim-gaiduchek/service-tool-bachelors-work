import React, { useMemo, useState } from 'react';

import { DownloadOutlined, FileOutlined } from '@ant-design/icons';
import { Button } from 'antd';
import { useTranslation } from 'react-i18next';

import { useApp } from 'components/antd';
import { joinClassNames } from 'utils/class-names';

import {
    formatDocumentSize,
    formatDocumentType,
} from 'features/domain/document';
import {
    areDocumentLinksExpired,
    ChatMessage,
    ChatMessageActions,
    isMessageDocumentArray,
    isPersistedMessage,
    MessageDocumentDto,
    MessageDocumentUploadStatus,
    useMessageDocumentUploadProgress,
} from 'features/domain/message';
import { compareDates } from 'features/domain/user';

import styles from './UserMessageFiles.module.scss';

interface UserMessageFileProps {
    document: MessageDocumentDto;
    message: ChatMessage;
    isOwn: boolean;
    onRefreshDocuments: ChatMessageActions['refreshDocuments'];
}

const UserMessageFile: React.FC<UserMessageFileProps> = ({
    document: { id, temporaryId, name, fileName, size, url },
    message,
    isOwn,
    onRefreshDocuments,
}) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.item.files',
    });
    const { notification } = useApp();
    const [isRefreshing, setIsRefreshing] = useState(false);

    const uploadProgress = useMessageDocumentUploadProgress(temporaryId);
    const isUploading = !message.processed && !!uploadProgress;

    const handleDownload = async (event: React.MouseEvent<HTMLElement>) => {
        if (!isPersistedMessage(message) || !areDocumentLinksExpired(message)) {
            return;
        }
        event.preventDefault();
        const downloadWindow = window.open('', '_blank');
        setIsRefreshing(true);
        try {
            const freshUrl = (await onRefreshDocuments(message))?.documents?.find(
                (document) => document.id === id,
            )?.url;
            if (!freshUrl) {
                throw new Error('Document link is not available');
            }
            if (downloadWindow) {
                downloadWindow.opener = null;
                downloadWindow.location.href = freshUrl;
            } else {
                window.open(freshUrl, '_blank', 'noopener,noreferrer');
            }
        } catch {
            downloadWindow?.close();
            notification.error({
                key: `chat-document-download-${id}`,
                title: t('downloadError'),
            });
        } finally {
            setIsRefreshing(false);
        }
    };

    return (
        <div className={joinClassNames(styles.file, isOwn && styles.fileOwn)}>
            <FileOutlined className={styles.icon} />
            <div className={styles.info}>
                <span className={styles.name}>{name || fileName}</span>
                <span className={styles.infoText}>
                    {formatDocumentType(fileName || name)}
                    {' · '}
                    {formatDocumentSize(size)}
                </span>
            </div>
            {isUploading ? (
                <MessageDocumentUploadStatus
                    temporaryId={temporaryId}
                    progress={uploadProgress}
                    size={20}
                />
            ) : (
                <Button
                    type="text"
                    icon={<DownloadOutlined />}
                    href={url}
                    target="_blank"
                    rel="noopener noreferrer"
                    loading={isRefreshing}
                    disabled={!url}
                    onClick={handleDownload}
                    aria-label={t('download')}
                    className={styles.download}
                />
            )}
        </div>
    );
};

interface UserMessageFilesProps {
    message: ChatMessage;
    isOwn: boolean;
    onRefreshDocuments: ChatMessageActions['refreshDocuments'];
}

export const UserMessageFiles: React.FC<UserMessageFilesProps> = ({
    message,
    isOwn,
    onRefreshDocuments,
}) => {
    const files = useMemo(() => {
        if (!isMessageDocumentArray(message.documents)) {
            return [];
        }
        return message.documents
            .filter(({ documentType }) => documentType === 'FILE')
            .sort((a, b) => compareDates(a.createdAt, b.createdAt));
    }, [message]);

    if (!files.length) {
        return null;
    }
    return (
        <div className={styles.container}>
            {files.map((document) => (
                <UserMessageFile
                    key={document.temporaryId ?? document.id}
                    document={document}
                    message={message}
                    isOwn={isOwn}
                    onRefreshDocuments={onRefreshDocuments}
                />
            ))}
        </div>
    );
};
