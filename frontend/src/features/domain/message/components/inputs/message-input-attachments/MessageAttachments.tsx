import React, { useState } from 'react';

import { Image, Upload, UploadFile } from 'antd';

import { getBase64FromFile } from 'features/files';

import styles from './MessageAttachments.module.scss';

interface MessageAttachmentsProps {
    files: UploadFile[];
    onChange: (files: UploadFile[]) => void;
    maxAttachments?: number;
}

export const MessageAttachments: React.FC<MessageAttachmentsProps> = ({
    files,
    onChange,
    maxAttachments,
}) => {
    const [previewOpen, setPreviewOpen] = useState(false);
    const [previewImage, setPreviewImage] = useState('');

    if (files.length === 0) {
        return null;
    }

    const handleChange = (fileList: UploadFile[]) => {
        onChange(fileList);
    };

    const handlePreview = async (file: UploadFile) => {
        let preview = file.url || file.preview;
        if (!preview && file.originFileObj) {
            preview = await getBase64FromFile(file.originFileObj);
        }
        if (!preview) {
            return;
        }
        setPreviewImage(preview);
        setPreviewOpen(true);
    };

    return (
        <div className={styles.container}>
            <Upload
                className={styles.upload}
                listType="picture-card"
                fileList={files}
                beforeUpload={() => false}
                showUploadList={{
                    showPreviewIcon: true,
                    showRemoveIcon: true,
                }}
                onChange={({ fileList }) => handleChange(fileList)}
                onPreview={handlePreview}
                maxCount={maxAttachments}
            />
            {previewImage && (
                <Image
                    src={previewImage}
                    preview={{
                        open: previewOpen,
                        actionsRender: () => null,
                        onOpenChange: (visible) => setPreviewOpen(visible),
                        afterOpenChange: (visible) =>
                            !visible && setPreviewImage(''),
                    }}
                    styles={{
                        root: {
                            display: 'none',
                        },
                    }}
                />
            )}
        </div>
    );
};
