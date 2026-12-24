import { useCallback, useState } from 'react';

import { UploadFile } from 'antd';
import { useTranslation } from 'react-i18next';

import { useApp } from 'components/antd';

import { createUploadFile } from 'features/files';

import { formatDocumentSize } from 'features/domain/document';
import {
    AttachmentMessageType,
    getAttachmentDocumentType,
    isAttachmentTooLarge,
    MAX_ATTACHMENT_SIZE,
    MAX_MESSAGE_ATTACHMENTS,
} from 'features/domain/message';

const joinFileNames = (files: File[]) =>
    files.map(({ name }) => name).join(', ');

export const useMessageAttachments = () => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.input.attachment',
    });
    const { notification } = useApp();

    const [files, setFiles] = useState<UploadFile[]>([]);
    const [messageType, setMessageType] = useState<AttachmentMessageType>();

    const changeFiles = useCallback((nextFiles: UploadFile[]) => {
        setFiles(nextFiles);
        if (nextFiles.length === 0) {
            setMessageType(undefined);
        }
    }, []);

    const addFiles = useCallback(
        (newFiles: File[], type: AttachmentMessageType) => {
            if (messageType && messageType !== type) {
                return;
            }
            const emptyFiles = newFiles.filter(({ size }) => size === 0);
            if (emptyFiles.length > 0) {
                notification.warning({
                    key: 'chat-attachments-empty',
                    title: t('emptyFiles', {
                        names: joinFileNames(emptyFiles),
                    }),
                });
            }
            const unsupportedFiles = newFiles.filter(
                (file) => !getAttachmentDocumentType(file, type),
            );
            if (unsupportedFiles.length > 0) {
                notification.warning({
                    key: 'chat-attachments-unsupported',
                    title: t('unsupportedFiles', {
                        names: joinFileNames(unsupportedFiles),
                    }),
                });
            }
            const tooLargeFiles = newFiles.filter((file) =>
                isAttachmentTooLarge(file, type),
            );
            if (tooLargeFiles.length > 0) {
                notification.warning({
                    key: 'chat-attachments-too-large',
                    title: t(
                        type === 'MEDIA' ? 'tooLargeMedia' : 'tooLargeFiles',
                        {
                            names: joinFileNames(tooLargeFiles),
                            imageSize: formatDocumentSize(
                                MAX_ATTACHMENT_SIZE.IMAGE,
                            ),
                            videoSize: formatDocumentSize(
                                MAX_ATTACHMENT_SIZE.VIDEO,
                            ),
                            fileSize: formatDocumentSize(
                                MAX_ATTACHMENT_SIZE.FILE,
                            ),
                        },
                    ),
                });
            }
            const freeSlots = MAX_MESSAGE_ATTACHMENTS - files.length;
            const acceptedFiles = newFiles.filter(
                (file) =>
                    file.size > 0 &&
                    !!getAttachmentDocumentType(file, type) &&
                    !isAttachmentTooLarge(file, type),
            );
            if (acceptedFiles.length > freeSlots) {
                notification.warning({
                    key: 'chat-attachments-limit',
                    title: t('limit', { count: MAX_MESSAGE_ATTACHMENTS }),
                });
            }
            const addedFiles = acceptedFiles
                .slice(0, Math.max(freeSlots, 0))
                .map(createUploadFile);
            if (addedFiles.length === 0) {
                return;
            }
            setFiles([...files, ...addedFiles]);
            setMessageType(type);
        },
        [files, messageType, notification, t],
    );

    const clear = useCallback(() => changeFiles([]), [changeFiles]);

    return { files, messageType, addFiles, changeFiles, clear };
};

export type UseMessageAttachmentsResult = ReturnType<
    typeof useMessageAttachments
>;
