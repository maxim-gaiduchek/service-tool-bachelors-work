import React from 'react';

import { LinkOutlined } from '@ant-design/icons';

import { joinClassNames } from 'utils/class-names';

import { ChatMessage, splitMessageTextByLinks } from 'features/domain/message';

import { UserMessageTextEditor } from './UserMessageTextEditor';

import styles from './UserMessageText.module.scss';

interface UserMessageTextProps {
    message: ChatMessage;
    isOwn: boolean;
    isEditing?: boolean;
    onEditSave?: (content: string) => void;
    onEditCancel?: () => void;
}

export const UserMessageText: React.FC<UserMessageTextProps> = ({
    message: { content },
    isOwn,
    isEditing = false,
    onEditSave,
    onEditCancel,
}) => {
    if (isEditing && onEditSave && onEditCancel) {
        return (
            <UserMessageTextEditor
                initialValue={content ?? ''}
                isOwn={isOwn}
                onSave={onEditSave}
                onCancel={onEditCancel}
            />
        );
    }
    if (!content) {
        return null;
    }
    return (
        <span className={joinClassNames(styles.text, isOwn && styles.textOwn)}>
            {splitMessageTextByLinks(content).map((part, index) =>
                part.type === 'link' ? (
                    <a
                        // eslint-disable-next-line react/no-array-index-key
                        key={index}
                        href={part.href}
                        target="_blank"
                        rel="noopener noreferrer"
                        className={styles.link}
                    >
                        <LinkOutlined className={styles.linkIcon} />
                        {part.value}
                    </a>
                ) : (
                    // eslint-disable-next-line react/no-array-index-key
                    <React.Fragment key={index}>{part.value}</React.Fragment>
                ),
            )}
        </span>
    );
};
