import React from 'react';

import { ChatMessage, ChatMessageActions } from 'features/domain/message';

import { UserMessageFiles } from './user-message-files';
import { UserMessageMedia } from './user-message-media';
import { UserMessageText } from './user-message-text';

import styles from './UserMessageContent.module.scss';

interface UserMessageContentProps {
    message: ChatMessage;
    isOwn: boolean;
    isVisible?: boolean;
    onRefreshDocuments: ChatMessageActions['refreshDocuments'];
    isEditing?: boolean;
    onEditSave?: (content: string) => void;
    onEditCancel?: () => void;
}

export const UserMessageContent: React.FC<UserMessageContentProps> = ({
    message,
    isOwn,
    isVisible = false,
    onRefreshDocuments,
    isEditing = false,
    onEditSave,
    onEditCancel,
}) => (
    <div className={styles.container}>
        <UserMessageMedia
            message={message}
            isVisible={isVisible}
            onRefreshDocuments={onRefreshDocuments}
        />

        <UserMessageFiles
            message={message}
            isOwn={isOwn}
            onRefreshDocuments={onRefreshDocuments}
        />

        <UserMessageText
            message={message}
            isOwn={isOwn}
            isEditing={isEditing}
            onEditSave={onEditSave}
            onEditCancel={onEditCancel}
        />
    </div>
);
