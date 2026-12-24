import React, { PropsWithChildren } from 'react';

import { FileOutlined, PictureOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { FileDropOverlay } from 'components/inputs';

import {
    AttachmentMessageType,
    MEDIA_ATTACHMENTS_ACCEPT,
} from 'features/domain/message';

export interface MessageAttachmentDropOverlayProps extends PropsWithChildren {
    onDrop: (files: File[], messageType: AttachmentMessageType) => void;
    filesCount: number;
    messageType?: AttachmentMessageType;
    maxAttachments: number;
    disabled?: boolean;
}

export const MessageAttachmentDropOverlay: React.FC<
    MessageAttachmentDropOverlayProps
> = ({
    children,
    onDrop,
    filesCount,
    messageType,
    maxAttachments,
    disabled = false,
}) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.input.attachment.overlay',
    });

    const hasMaxAttachments = filesCount >= maxAttachments;
    const isTypeDisabled = (type: AttachmentMessageType) =>
        hasMaxAttachments || (messageType !== undefined && messageType !== type);

    return (
        <FileDropOverlay
            disabled={disabled}
            configs={[
                {
                    key: 'media',
                    label: t('media.label'),
                    description: t('media.description', {
                        count: maxAttachments,
                    }),
                    icon: <PictureOutlined />,
                    accept: MEDIA_ATTACHMENTS_ACCEPT,
                    disabled: isTypeDisabled('MEDIA'),
                    onDrop: (files) => onDrop(files, 'MEDIA'),
                },
                {
                    key: 'files',
                    label: t('files.label'),
                    description: t('files.description', {
                        count: maxAttachments,
                    }),
                    icon: <FileOutlined />,
                    disabled: isTypeDisabled('FILE'),
                    onDrop: (files) => onDrop(files, 'FILE'),
                },
            ]}
        >
            {children}
        </FileDropOverlay>
    );
};
