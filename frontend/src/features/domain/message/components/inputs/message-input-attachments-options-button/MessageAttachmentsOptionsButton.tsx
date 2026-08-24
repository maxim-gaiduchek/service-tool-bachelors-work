import React from 'react';

import {
    FileOutlined,
    PaperClipOutlined,
    PictureOutlined,
} from '@ant-design/icons';
import { Button, Dropdown, MenuProps, Upload, UploadFile } from 'antd';
import { useTranslation } from 'react-i18next';

import { MessageType } from 'features/domain/message';

interface MessageAttachmentsOptionsButtonProps {
    files: UploadFile[];
    messageType: MessageType | undefined;
    onChange: (files: UploadFile[], newMessageType: MessageType) => void;
    maxAttachments?: number;
}

export const MessageAttachmentsOptionsButton: React.FC<
    MessageAttachmentsOptionsButtonProps
> = ({ files, onChange, messageType, maxAttachments }) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.input.attachment.button',
    });

    const handleChange = (
        fileList: UploadFile[],
        newMessageType: MessageType,
    ) => {
        onChange(fileList, newMessageType);
    };

    const hasMaxAttachments =
        !!maxAttachments && files.length >= maxAttachments;

    const menuItems: MenuProps['items'] = [
        {
            key: 'images',
            icon: <PictureOutlined />,
            label: (
                <Upload
                    multiple
                    fileList={files}
                    accept="image/*"
                    beforeUpload={() => false}
                    showUploadList={false}
                    onChange={({ fileList }) => handleChange(fileList, 'IMAGE')}
                    maxCount={maxAttachments}
                    disabled={
                        hasMaxAttachments ||
                        (messageType !== undefined && messageType !== 'IMAGE')
                    }
                >
                    {t('dropdown.images.label')}
                </Upload>
            ),
        },
        {
            key: 'files',
            icon: <FileOutlined />,
            label: (
                <Upload
                    multiple
                    fileList={files}
                    beforeUpload={() => false}
                    showUploadList={false}
                    onChange={({ fileList }) => handleChange(fileList, 'FILE')}
                    maxCount={maxAttachments}
                    disabled={
                        hasMaxAttachments ||
                        (messageType !== undefined && messageType !== 'FILE')
                    }
                >
                    {t('dropdown.files.label')}
                </Upload>
            ),
        },
    ];

    return (
        <Dropdown
            menu={{
                items: menuItems,
            }}
            trigger={['click']}
        >
            <Button
                icon={<PaperClipOutlined />}
                type="primary"
                style={{
                    borderRadius: '0 0 0 16px',
                    border: 'none',
                    height: '100%',
                }}
            />
        </Dropdown>
    );
};
