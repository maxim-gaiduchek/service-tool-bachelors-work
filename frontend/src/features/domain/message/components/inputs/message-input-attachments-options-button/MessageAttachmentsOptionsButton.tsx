import React, { useRef } from 'react';

import {
    FileOutlined,
    PaperClipOutlined,
    PictureOutlined,
} from '@ant-design/icons';
import { Button, Dropdown, MenuProps } from 'antd';
import { useTranslation } from 'react-i18next';

import {
    AttachmentMessageType,
    MEDIA_ATTACHMENTS_ACCEPT,
} from 'features/domain/message';

import styles from './MessageAttachmentsOptionsButton.module.scss';

interface MessageAttachmentsOptionsButtonProps {
    filesCount: number;
    messageType: AttachmentMessageType | undefined;
    maxAttachments: number;
    onAdd: (files: File[], messageType: AttachmentMessageType) => void;
}

export const MessageAttachmentsOptionsButton: React.FC<
    MessageAttachmentsOptionsButtonProps
> = ({ filesCount, messageType, maxAttachments, onAdd }) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.input.attachment.button',
    });

    const mediaInputRef = useRef<HTMLInputElement>(null);
    const filesInputRef = useRef<HTMLInputElement>(null);

    const hasMaxAttachments = filesCount >= maxAttachments;
    const isTypeDisabled = (type: AttachmentMessageType) =>
        hasMaxAttachments || (messageType !== undefined && messageType !== type);

    const handleInputChange =
        (type: AttachmentMessageType) =>
        (event: React.ChangeEvent<HTMLInputElement>) => {
            const files = Array.from(event.target.files ?? []);
            // eslint-disable-next-line no-param-reassign
            event.target.value = '';
            if (files.length > 0) {
                onAdd(files, type);
            }
        };

    const items: MenuProps['items'] = [
        {
            key: 'media',
            icon: <PictureOutlined />,
            label: t('dropdown.media.label'),
            disabled: isTypeDisabled('MEDIA'),
            onClick: () => mediaInputRef.current?.click(),
        },
        {
            key: 'files',
            icon: <FileOutlined />,
            label: t('dropdown.files.label'),
            disabled: isTypeDisabled('FILE'),
            onClick: () => filesInputRef.current?.click(),
        },
    ];

    return (
        <>
            <Dropdown menu={{ items }} trigger={['click']} placement="topLeft">
                <Button
                    type="text"
                    shape="circle"
                    icon={<PaperClipOutlined />}
                    aria-label={t('label')}
                    className={styles.button}
                />
            </Dropdown>
            <input
                ref={mediaInputRef}
                type="file"
                accept={MEDIA_ATTACHMENTS_ACCEPT}
                multiple
                hidden
                onChange={handleInputChange('MEDIA')}
            />
            <input
                ref={filesInputRef}
                type="file"
                multiple
                hidden
                onChange={handleInputChange('FILE')}
            />
        </>
    );
};
