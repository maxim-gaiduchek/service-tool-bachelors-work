import React from 'react';

import { ChatMessage } from 'features/domain/message';

import { UserMessageFiles } from './user-message-files';
import { UserMessageImages } from './user-message-images';
import { UserMessageText } from './user-message-text';

import styles from './UserMessageContent.module.scss';

interface UserMessageContentProps {
    message: ChatMessage;
    isCurrentUser: boolean;
    isVisible?: boolean;
    isEditing?: boolean;
    onEditSave?: (content: string) => void;
    onEditCancel?: () => void;
}

export const UserMessageContent: React.FC<UserMessageContentProps> = ({
    message,
    isCurrentUser,
    isVisible = false,
    isEditing = false,
    onEditSave,
    onEditCancel,
}) => (
    <div className={styles.container}>
        <UserMessageImages message={message} isVisible={isVisible} />

        <UserMessageFiles message={message} isCurrentUser={isCurrentUser} />

        <UserMessageText
            message={message}
            isCurrentUser={isCurrentUser}
            isEditing={isEditing}
            onEditSave={onEditSave}
            onEditCancel={onEditCancel}
        />
    </div>
);
