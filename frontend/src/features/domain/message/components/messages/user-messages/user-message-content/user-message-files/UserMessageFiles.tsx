import React, { useEffect, useMemo, useRef } from 'react';

import { DownloadOutlined, FileOutlined } from '@ant-design/icons';
import { Button, Flex, Progress, Space, Typography } from 'antd';

import {
    formatDocumentSize,
    formatDocumentType,
} from 'features/domain/document';
import {
    ChatMessage,
    isMessageDocumentArray,
    useMessageDocumentsUpload,
} from 'features/domain/message';
import { compareDates } from 'features/domain/user';

import styles from './UserMessageFiles.module.scss';

interface UserMessageFilesProps {
    message: ChatMessage;
    isCurrentUser: boolean;
}

export const UserMessageFiles: React.FC<UserMessageFilesProps> = ({
    message,
    isCurrentUser,
}) => {
    const { uploadDocuments, progressByUid } = useMessageDocumentsUpload();

    const uploadStartedRef = useRef(false);

    const files = useMemo(() => {
        if (
            !('documents' in message) ||
            !isMessageDocumentArray(message.documents)
        ) {
            return [];
        }

        return message.documents
            .filter((document) => document.documentType === 'DOCUMENT')
            .sort((a, b) => compareDates(a.createdAt, b.createdAt));
    }, [message]);

    const filesToUpload = useMemo(
        () =>
            files.filter(
                (document) =>
                    document.file?.originFileObj && document.uploadUrl,
            ),
        [files],
    );

    useEffect(() => {
        if (!filesToUpload.length || uploadStartedRef.current) {
            return;
        }

        uploadStartedRef.current = true;

        uploadDocuments({ documents: filesToUpload });
    }, [filesToUpload, uploadDocuments]);

    if (!files.length) {
        return null;
    }

    return (
        <Flex vertical gap={6} className={styles.container}>
            {files.map(({ id, name, fileName, size, url, file, uploadUrl }) => {
                const uploadProgress = file
                    ? progressByUid[file.uid]
                    : undefined;

                const isFileUploading =
                    !message.processed && !!file?.originFileObj && !!uploadUrl;

                const isUploadError = uploadProgress?.status === 'error';

                return (
                    <Flex
                        key={`user-content-file-${id ?? file?.uid ?? fileName}`}
                        align="center"
                        gap={8}
                        className={`${styles.file} ${
                            isCurrentUser ? styles.fileCurrent : ''
                        }`}
                    >
                        <FileOutlined className={styles.icon} />

                        <Flex vertical flex={1} className={styles.info}>
                            <Typography.Text ellipsis className={styles.name}>
                                {name || fileName}
                            </Typography.Text>

                            <Space>
                                <Typography.Text className={styles.infoText}>
                                    {formatDocumentType(fileName || name)}
                                </Typography.Text>

                                <Typography.Text className={styles.infoText}>
                                    {formatDocumentSize(size)}
                                </Typography.Text>
                            </Space>
                        </Flex>

                        {isFileUploading ? (
                            <Progress
                                type="circle"
                                strokeColor="white"
                                percent={uploadProgress?.percent ?? 0}
                                size={20}
                                showInfo={false}
                                status={isUploadError ? 'exception' : 'active'}
                            />
                        ) : (
                            <Button
                                type="text"
                                icon={<DownloadOutlined />}
                                href={url}
                                target="_blank"
                                rel="noopener noreferrer"
                            />
                        )}
                    </Flex>
                );
            })}
        </Flex>
    );
};
