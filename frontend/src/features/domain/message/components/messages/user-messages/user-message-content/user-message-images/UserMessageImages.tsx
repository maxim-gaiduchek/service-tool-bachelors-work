import React, { useEffect, useMemo, useRef, useState } from 'react';

import { Image, Progress } from 'antd';

import {
    ChatMessage,
    isMessageDocumentArray,
    useMessageDocumentsUpload,
} from 'features/domain/message';
import { compareDates } from 'features/domain/user';

import styles from './UserMessageImages.module.scss';
import { LoadingOutlined } from '@ant-design/icons';

const getSingleImageSize = (width?: number, height?: number) => {
    if (!width || !height) {
        return undefined;
    }

    const maxSize = 420;

    const scale = Math.min(maxSize / width, maxSize / height, 1);

    return {
        width: width * scale,
        height: height * scale,
    };
};

interface UserMessageImagesProps {
    message: ChatMessage;
    isVisible?: boolean;
}

export const UserMessageImages: React.FC<UserMessageImagesProps> = ({
    message,
    isVisible = false,
}) => {
    const { uploadDocuments, progressByUid } = useMessageDocumentsUpload();

    const uploadStartedRef = useRef(false);

    const [loadedImages, setLoadedImages] = useState<Set<string>>(
        () => new Set(),
    );

    const images = useMemo(() => {
        if (
            !('documents' in message) ||
            !isMessageDocumentArray(message.documents)
        ) {
            return [];
        }

        return message.documents
            .filter((document) => document.documentType === 'IMAGE')
            .sort((a, b) => compareDates(a.createdAt, b.createdAt));
    }, [message]);

    const imagesToUpload = useMemo(
        () =>
            images.filter(
                (document) =>
                    document.file?.originFileObj && document.uploadUrl,
            ),
        [images],
    );

    useEffect(() => {
        if (!imagesToUpload.length || uploadStartedRef.current) {
            return;
        }

        uploadStartedRef.current = true;

        uploadDocuments({ documents: imagesToUpload });
    }, [imagesToUpload, uploadDocuments]);

    useEffect(() => {
        setLoadedImages(new Set());
        uploadStartedRef.current = false;
    }, [message]);

    if (!images.length) {
        return null;
    }

    const count = images.length;
    const isLastAlone = count % 3 === 1 && count > 1;

    return (
        <Image.PreviewGroup>
            <div
                className={`${styles.grid} ${count === 1 ? styles.single : ''}`}
            >
                {images.map(
                    (
                        { id, url, name, file, uploadUrl, width, height },
                        index,
                    ) => {
                        const imageId = String(id ?? file?.uid ?? name);

                        const isLast = index === count - 1;

                        const uploadProgress = file
                            ? progressByUid[file.uid]
                            : undefined;

                        const isUploading =
                            !message.processed &&
                            !!file?.originFileObj &&
                            !!uploadUrl;

                        const isUploadError =
                            uploadProgress?.status === 'error';

                        const isLoaded =
                            !!file?.originFileObj || loadedImages.has(imageId);

                        const singleImageSize =
                            count === 1
                                ? getSingleImageSize(width, height)
                                : undefined;

                        return (
                            <div
                                key={`user-content-image-${imageId}`}
                                className={`${styles.item} ${
                                    isLast && isLastAlone ? styles.last : ''
                                }`}
                                style={
                                    singleImageSize
                                        ? {
                                              width: singleImageSize.width,
                                              height: singleImageSize.height,
                                          }
                                        : undefined
                                }
                            >
                                {!isLoaded && (
                                    <div className={styles.imagePlaceholder} >
                                        <LoadingOutlined />
                                    </div>
                                )}

                                <Image
                                    src={isVisible ? url : undefined}
                                    alt={name}
                                    preview={
                                        isUploading
                                            ? undefined
                                            : {
                                                  mask: true,
                                              }
                                    }
                                    className={
                                        isLoaded
                                            ? styles.imageLoaded
                                            : styles.imageLoading
                                    }
                                    onLoad={() => {
                                        setLoadedImages((current) => {
                                            const next = new Set(current);
                                            next.add(imageId);
                                            return next;
                                        });
                                    }}
                                />

                                {isUploading && (
                                    <div className={styles.uploadOverlay}>
                                        <Progress
                                            type="circle"
                                            strokeColor="white"
                                            percent={
                                                uploadProgress?.percent ?? 0
                                            }
                                            size={30}
                                            showInfo={false}
                                            status={
                                                isUploadError
                                                    ? 'exception'
                                                    : 'active'
                                            }
                                        />
                                    </div>
                                )}
                            </div>
                        );
                    },
                )}
            </div>
        </Image.PreviewGroup>
    );
};
