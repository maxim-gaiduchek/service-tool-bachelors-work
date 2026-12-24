import React, { useState } from 'react';

import { InboxOutlined } from '@ant-design/icons';
import {
    App,
    DraggerProps,
    GetProp,
    Image,
    Typography,
    Upload,
    UploadFile,
    UploadProps,
} from 'antd';
import ImgCrop from 'antd-img-crop';
import { useTranslation } from 'react-i18next';

import { getBase64FromFile } from 'features/files';

import styles from './CustomFileUploadDragger.module.scss';

type FileType = Parameters<GetProp<UploadProps, 'beforeUpload'>>[0];

export interface CustomUploadProps {
    imageUpload?: boolean;
    cutImage?: boolean;
    maxCount?: number;
    onFileCustomChange?: DraggerProps['onChange'];
}

const IMAGE_MIME_TYPES = ['image/png', 'image/jpg', 'image/jpeg'];

export const CustomFileUploadDragger: React.FC<
    CustomUploadProps & DraggerProps
> = ({
    imageUpload = false,
    cutImage = false,
    maxCount = 1,
    onFileCustomChange,
    onChange,
    ...draggerProps
}) => {
    const { notification } = App.useApp();

    const { t } = useTranslation('common', { keyPrefix: 'fileUpload' });

    const [previewOpen, setPreviewOpen] = useState(false);
    const [previewImage, setPreviewImage] = useState('');

    const onDraggerChange: UploadProps['onChange'] = (filesList) => {
        onChange?.(filesList);
        onFileCustomChange?.(filesList);
    };

    const validateImageType = (file: File | UploadFile) => {
        const fileType = 'type' in file ? file.type : undefined;
        if (imageUpload && fileType && !IMAGE_MIME_TYPES.includes(fileType)) {
            notification.error({
                description: t('invalidFileType', {
                    fileTypes: IMAGE_MIME_TYPES.map((type) =>
                        type.split('/')[1].toUpperCase(),
                    ).join(', '),
                    type: t('types.images'),
                }),
            });
            return false;
        }
        return true;
    };

    const beforeUpload: UploadProps['beforeUpload'] = (file) => {
        if (!validateImageType(file)) {
            return Upload.LIST_IGNORE;
        }
        return false;
    };

    const handlePreview = async (file: UploadFile) => {
        let customFile = file;
        if (!customFile.url && !customFile.preview) {
            customFile = {
                ...customFile,
                preview: await getBase64FromFile(
                    customFile.originFileObj as FileType,
                ),
            };
        }
        setPreviewImage(customFile.url || (customFile.preview as string));
        setPreviewOpen(true);
    };

    let dragger = (
        <Upload.Dragger
            listType="picture-card"
            onChange={onDraggerChange}
            onPreview={handlePreview}
            beforeUpload={cutImage ? undefined : beforeUpload}
            maxCount={maxCount}
            accept={imageUpload ? IMAGE_MIME_TYPES.join(',') : undefined}
            {...draggerProps}
            classNames={{ list: styles.list }}
            customRequest={({ onSuccess }) => onSuccess?.('ok')}
        >
            <InboxOutlined className={styles.icon} />
            <Typography.Paragraph>
                {t('uploadHint', {
                    type: t(`types.${imageUpload ? 'image' : 'file'}`),
                })}
            </Typography.Paragraph>
        </Upload.Dragger>
    );

    if (imageUpload && cutImage) {
        dragger = (
            <ImgCrop
                beforeCrop={(file) => validateImageType(file)}
                rotationSlider
            >
                {dragger}
            </ImgCrop>
        );
    }
    return (
        <>
            {dragger}
            {previewImage && (
                <Image.PreviewGroup
                    preview={{
                        open: previewOpen,
                        actionsRender: () => null,
                        countRender: () => null,
                        onOpenChange: (visible) => setPreviewOpen(visible),
                        afterOpenChange: (visible) =>
                            !visible && setPreviewImage(''),
                    }}
                >
                    <Image rootClassName={styles.hidden} src={previewImage} />
                </Image.PreviewGroup>
            )}
        </>
    );
};
