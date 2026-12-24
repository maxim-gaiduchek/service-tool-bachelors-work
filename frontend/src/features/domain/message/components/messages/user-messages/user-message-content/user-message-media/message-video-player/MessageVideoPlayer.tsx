import React, { useRef, useState } from 'react';

import { DownloadOutlined } from '@ant-design/icons';
import { Button, Result } from 'antd';
import { useTranslation } from 'react-i18next';

import {
    ChatMessage,
    ChatMessageActions,
    isPersistedMessage,
    MessageDocumentDto,
} from 'features/domain/message';

import styles from './MessageVideoPlayer.module.scss';

interface MessageVideoPlayerProps {
    video: MessageDocumentDto;
    message: ChatMessage;
    onRefreshDocuments: ChatMessageActions['refreshDocuments'];
}

export const MessageVideoPlayer: React.FC<MessageVideoPlayerProps> = ({
    video: { url, posterUrl, name },
    message,
    onRefreshDocuments,
}) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.item.media',
    });
    const [refreshedUrl, setRefreshedUrl] = useState<string>();
    const [failedUrl, setFailedUrl] = useState<string>();
    const currentTimeRef = useRef(0);

    const handleError = () => {
        if (refreshedUrl !== url && isPersistedMessage(message)) {
            setRefreshedUrl(url);
            onRefreshDocuments(message).catch(() => setFailedUrl(url));
            return;
        }
        setFailedUrl(url);
    };

    if (failedUrl === url) {
        return (
            <Result
                status="warning"
                title={t('unsupported')}
                className={styles.result}
                extra={
                    <Button
                        type="primary"
                        icon={<DownloadOutlined />}
                        href={url}
                        target="_blank"
                        rel="noopener noreferrer"
                    >
                        {t('download')}
                    </Button>
                }
            />
        );
    }

    return (
        // eslint-disable-next-line jsx-a11y/media-has-caption
        <video
            className={styles.video}
            src={url}
            poster={posterUrl}
            aria-label={name}
            controls
            playsInline
            preload="metadata"
            onTimeUpdate={({ currentTarget }) => {
                currentTimeRef.current = currentTarget.currentTime;
            }}
            onLoadedMetadata={({ currentTarget }) => {
                if (currentTimeRef.current > 0) {
                    // eslint-disable-next-line no-param-reassign
                    currentTarget.currentTime = currentTimeRef.current;
                }
            }}
            onError={handleError}
        />
    );
};
