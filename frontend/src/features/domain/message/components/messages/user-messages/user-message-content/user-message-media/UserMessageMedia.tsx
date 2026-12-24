import React, { useMemo, useState } from 'react';

import {
    CaretRightFilled,
    LoadingOutlined,
    VideoCameraOutlined,
    WarningOutlined,
} from '@ant-design/icons';
import { Image } from 'antd';
import { useTranslation } from 'react-i18next';

import { joinClassNames } from 'utils/class-names';

import { formatDocumentDuration } from 'features/domain/document';
import {
    ChatMessage,
    ChatMessageActions,
    isMediaDocument,
    isMessageDocumentArray,
    isPersistedMessage,
    MessageDocumentDto,
    MessageDocumentUploadStatus,
    useMessageDocumentUploadProgress,
} from 'features/domain/message';
import { compareDates } from 'features/domain/user';

import { MessageVideoPlayer } from './message-video-player';

import styles from './UserMessageMedia.module.scss';

const SINGLE_MEDIA_MAX_SIZE = 420;
const MEDIA_GAP = 4;
const MAX_MEDIA_PER_ROW = 3;
const TARGET_ROW_HEIGHT = 150;
const MIN_MEDIA_WIDTH = 100;
const MIN_MEDIA_RATIO = 0.75;
const MAX_MEDIA_RATIO = 2;

const getMediaRatio = (width?: number, height?: number) => {
    if (!width || !height) {
        return 1;
    }
    return Math.min(Math.max(width / height, MIN_MEDIA_RATIO), MAX_MEDIA_RATIO);
};

const getRowCost = (ratios: number[]) => {
    const height =
        (SINGLE_MEDIA_MAX_SIZE - MEDIA_GAP * (ratios.length - 1)) /
        ratios.reduce((sum, ratio) => sum + ratio, 0);
    const narrowness = ratios.reduce(
        (sum, ratio) =>
            sum + Math.max(0, MIN_MEDIA_WIDTH - ratio * height) ** 2,
        0,
    );
    return (height - TARGET_ROW_HEIGHT) ** 2 + narrowness;
};

const splitIntoRows = <T,>(items: T[], ratios: number[]): T[][] => {
    const costs = [0];
    const rowStarts = [0];
    for (let end = 1; end <= items.length; end += 1) {
        costs[end] = Infinity;
        const maxSize = Math.min(MAX_MEDIA_PER_ROW, end);
        for (let size = 1; size <= maxSize; size += 1) {
            const start = end - size;
            const cost = costs[start] + getRowCost(ratios.slice(start, end));
            if (cost < costs[end]) {
                costs[end] = cost;
                rowStarts[end] = start;
            }
        }
    }
    const rows: T[][] = [];
    for (let end = items.length; end > 0; end = rowStarts[end]) {
        rows.unshift(items.slice(rowStarts[end], end));
    }
    return rows;
};

const getSingleMediaSize = (width?: number, height?: number) => {
    if (!width || !height) {
        return undefined;
    }
    const scale = Math.min(
        SINGLE_MEDIA_MAX_SIZE / width,
        SINGLE_MEDIA_MAX_SIZE / height,
        1,
    );
    return { width: width * scale, height: height * scale };
};

const getMediaKey = (media: MessageDocumentDto) =>
    media.temporaryId ?? media.id;

interface UserMessageMediaItemProps {
    media: MessageDocumentDto;
    message: ChatMessage;
    isVisible: boolean;
    single: boolean;
    onRefreshDocuments: ChatMessageActions['refreshDocuments'];
    onOpen: () => void;
}

const useLoadableUrl = (
    url: string | undefined,
    message: ChatMessage,
    onRefreshDocuments: ChatMessageActions['refreshDocuments'],
) => {
    const [loadedUrl, setLoadedUrl] = useState<string>();
    const [failedUrl, setFailedUrl] = useState<string>();
    const [refreshedUrl, setRefreshedUrl] = useState<string>();

    const handleError = () => {
        if (refreshedUrl !== url && isPersistedMessage(message)) {
            setRefreshedUrl(url);
            onRefreshDocuments(message).catch(() => setFailedUrl(url));
            return;
        }
        setFailedUrl(url);
    };

    return {
        isLoaded: !!url && loadedUrl === url,
        isFailed: !!url && failedUrl === url,
        handleLoad: () => setLoadedUrl(url),
        handleError,
    };
};

const UserMessageMediaItem: React.FC<UserMessageMediaItemProps> = ({
    media: {
        temporaryId,
        url,
        posterUrl,
        name,
        width,
        height,
        documentType,
        duration,
    },
    message,
    isVisible,
    single,
    onRefreshDocuments,
    onOpen,
}) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.item.media',
    });
    const isVideo = documentType === 'VIDEO';
    const imageUrl = isVideo ? posterUrl : url;
    const { isLoaded, isFailed, handleLoad, handleError } = useLoadableUrl(
        imageUrl,
        message,
        onRefreshDocuments,
    );

    const uploadProgress = useMessageDocumentUploadProgress(temporaryId);
    const isUploading = !message.processed && !!uploadProgress;
    const canOpen = !isUploading && (isVideo || isLoaded);
    const ratio = getMediaRatio(width, height);
    const itemStyle: React.CSSProperties | undefined = single
        ? getSingleMediaSize(width, height)
        : { flexGrow: ratio, aspectRatio: ratio };
    const durationText = formatDocumentDuration(duration);

    const renderPlaceholder = () => {
        if (isVideo && (!imageUrl || isFailed)) {
            return (
                <div
                    className={joinClassNames(
                        styles.overlay,
                        styles.placeholder,
                    )}
                >
                    <VideoCameraOutlined />
                </div>
            );
        }
        if (isLoaded) {
            return null;
        }
        return (
            <div className={styles.overlay}>
                {isFailed ? <WarningOutlined /> : <LoadingOutlined />}
            </div>
        );
    };

    return (
        <div
            className={joinClassNames(styles.item, canOpen && styles.clickable)}
            style={itemStyle}
            role="button"
            tabIndex={canOpen ? 0 : -1}
            aria-disabled={!canOpen}
            aria-label={isVideo ? t('play', { name }) : name}
            onClick={canOpen ? onOpen : undefined}
            onKeyDown={(event) => {
                if (canOpen && (event.key === 'Enter' || event.key === ' ')) {
                    event.preventDefault();
                    onOpen();
                }
            }}
        >
            {renderPlaceholder()}
            {imageUrl && (
                <Image
                    src={isVisible ? imageUrl : undefined}
                    alt={name}
                    preview={false}
                    className={isLoaded ? undefined : styles.imageLoading}
                    onLoad={handleLoad}
                    onError={handleError}
                />
            )}
            {isVideo && !isUploading && (
                <>
                    <span className={styles.play}>
                        <CaretRightFilled />
                    </span>
                    {durationText && (
                        <span className={styles.duration}>{durationText}</span>
                    )}
                </>
            )}
            {isUploading && (
                <div className={styles.overlay}>
                    <MessageDocumentUploadStatus
                        temporaryId={temporaryId}
                        progress={uploadProgress}
                        size={30}
                    />
                </div>
            )}
        </div>
    );
};

interface UserMessageMediaProps {
    message: ChatMessage;
    isVisible?: boolean;
    onRefreshDocuments: ChatMessageActions['refreshDocuments'];
}

export const UserMessageMedia: React.FC<UserMessageMediaProps> = ({
    message,
    isVisible = false,
    onRefreshDocuments,
}) => {
    const [previewIndex, setPreviewIndex] = useState<number>();

    const rows = useMemo(() => {
        if (!isMessageDocumentArray(message.documents)) {
            return [];
        }
        const media = message.documents
            .filter(isMediaDocument)
            .sort((a, b) => compareDates(a.createdAt, b.createdAt));
        return splitIntoRows(
            media,
            media.map(({ width, height }) => getMediaRatio(width, height)),
        );
    }, [message]);
    const media = useMemo(() => rows.flat(), [rows]);

    if (!media.length) {
        return null;
    }

    const single = media.length === 1;
    const isVideoAt = (index: number) => media[index]?.documentType === 'VIDEO';
    const renderPreview = (
        originalNode: React.ReactElement,
        { current }: { current: number },
    ) =>
        isVideoAt(current) ? (
            <MessageVideoPlayer
                key={getMediaKey(media[current])}
                video={media[current]}
                message={message}
                onRefreshDocuments={onRefreshDocuments}
            />
        ) : (
            originalNode
        );

    return (
        <Image.PreviewGroup
            items={media.map(({ url, posterUrl, documentType }) =>
                documentType === 'VIDEO' ? (posterUrl ?? url) : url,
            )}
            preview={{
                open: previewIndex !== undefined,
                current: previewIndex ?? 0,
                onOpenChange: (open) => !open && setPreviewIndex(undefined),
                onChange: (current) => setPreviewIndex(current),
                imageRender: renderPreview,
                actionsRender: (originalNode, { current }) =>
                    isVideoAt(current) ? null : originalNode,
            }}
        >
            <div
                className={joinClassNames(styles.grid, single && styles.single)}
            >
                {rows.map((row) => (
                    <div
                        key={row.map(getMediaKey).join()}
                        className={styles.row}
                    >
                        {row.map((item) => (
                            <UserMessageMediaItem
                                key={getMediaKey(item)}
                                media={item}
                                message={message}
                                isVisible={isVisible}
                                single={single}
                                onRefreshDocuments={onRefreshDocuments}
                                onOpen={() =>
                                    setPreviewIndex(media.indexOf(item))
                                }
                            />
                        ))}
                    </div>
                ))}
            </div>
        </Image.PreviewGroup>
    );
};
