import React, { useState } from 'react';

import { Image, Upload, UploadFile, UploadProps } from 'antd';

import { getBase64FromFile, getVideoPosterDataUrl } from 'features/files';

import {
    AttachmentMessageType,
    getMediaDocumentType,
} from 'features/domain/message';

import styles from './MessageAttachments.module.scss';

interface MessageAttachmentsProps {
    files: UploadFile[];
    messageType: AttachmentMessageType | undefined;
    onChange: (files: UploadFile[]) => void;
}

const previewFile: UploadProps['previewFile'] = (file) =>
    getMediaDocumentType(file.type) === 'VIDEO'
        ? getVideoPosterDataUrl(file).catch(() => '')
        : getBase64FromFile(file);

const isImageFile = (file: UploadFile) =>
    getMediaDocumentType(file.type) === 'IMAGE';

export const MessageAttachments: React.FC<MessageAttachmentsProps> = ({
    files,
    messageType,
    onChange,
}) => {
    const [previewImage, setPreviewImage] = useState<string>();

    if (files.length === 0) {
        return null;
    }

    const isMedia = messageType === 'MEDIA';

    const handlePreview = async (file: UploadFile) => {
        if (!isImageFile(file)) {
            return;
        }
        const preview =
            file.url ||
            file.thumbUrl ||
            (file.originFileObj &&
                (await getBase64FromFile(file.originFileObj)));
        if (preview) {
            setPreviewImage(preview);
        }
    };

    return (
        <div className={styles.container}>
            <Upload
                className={styles.upload}
                listType={isMedia ? 'picture-card' : 'text'}
                fileList={files}
                beforeUpload={() => false}
                previewFile={previewFile}
                showUploadList={{
                    showPreviewIcon: (file) => isMedia && isImageFile(file),
                    showRemoveIcon: true,
                }}
                onChange={({ fileList }) => onChange(fileList)}
                onPreview={isMedia ? handlePreview : undefined}
                openFileDialogOnClick={false}
            />
            {previewImage && (
                <Image
                    src={previewImage}
                    preview={{
                        open: true,
                        actionsRender: () => null,
                        onOpenChange: (open) =>
                            !open && setPreviewImage(undefined),
                    }}
                    styles={{ root: { display: 'none' } }}
                />
            )}
        </div>
    );
};
