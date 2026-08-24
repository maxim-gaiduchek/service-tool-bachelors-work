import React, { PropsWithChildren } from 'react';

import { FileOutlined, PictureOutlined } from '@ant-design/icons';
import type { UploadFile } from 'antd';
import { useTranslation } from 'react-i18next';

import { FileDropOverlay } from 'components/inputs';

import { MessageType } from 'features/domain/message';

export interface MessageAttachmentDropOverlayProps extends PropsWithChildren {
    onDrop: (files: UploadFile[], messageType: MessageType) => void;
    files: UploadFile[];
    messageType?: MessageType;
    maxAttachments?: number;
}

export const MessageAttachmentDropOverlay: React.FC<
    MessageAttachmentDropOverlayProps
> = ({ children, onDrop, files, messageType, maxAttachments }) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.input.attachment.overlay',
    });

    const hasMaxAttachments =
        !!maxAttachments && files.length >= maxAttachments;

    return (
        <FileDropOverlay
            configs={[
                {
                    key: 'images',
                    label: t('images.label'),
                    description:
                        maxAttachments &&
                        t('images.description', {
                            count: maxAttachments,
                        }),
                    icon: <PictureOutlined />,
                    accept: 'image/*',
                    multiple: true,
                    maxCount: maxAttachments,
                    fileList: files,
                    disabled:
                        hasMaxAttachments ||
                        (messageType !== undefined && messageType !== 'IMAGE'),
                    onDrop: (newFiles) => onDrop(newFiles, 'IMAGE'),
                },
                {
                    key: 'files',
                    label: t('files.label'),
                    description:
                        maxAttachments &&
                        t('files.description', {
                            count: maxAttachments,
                        }),
                    icon: <FileOutlined />,
                    accept: '*',
                    multiple: true,
                    maxCount: maxAttachments,
                    fileList: files,
                    disabled:
                        hasMaxAttachments ||
                        (messageType !== undefined && messageType !== 'FILE'),
                    onDrop: (newFiles) => onDrop(newFiles, 'FILE'),
                },
            ]}
        >
            {children}
        </FileDropOverlay>
    );
};
