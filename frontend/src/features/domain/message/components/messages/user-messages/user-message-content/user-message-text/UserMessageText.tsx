import React, { useEffect, useRef, useState } from 'react';

import { CloseOutlined, SendOutlined } from '@ant-design/icons';
import { Button, Input, Space, Typography } from 'antd';
import { TextAreaRef } from 'antd/es/input/TextArea';

import { ChatMessage } from 'features/domain/message';

import styles from './UserMessageText.module.scss';

interface UserMessageTextProps {
    message: ChatMessage;
    isCurrentUser: boolean;
    isEditing?: boolean;
    onEditSave?: (content: string) => void;
    onEditCancel?: () => void;
}

export const UserMessageText: React.FC<UserMessageTextProps> = ({
    message,
    isCurrentUser,
    isEditing = false,
    onEditSave,
    onEditCancel,
}) => {
    const { content } = message;

    const [value, setValue] = useState(content ?? '');

    const textAreaRef = useRef<TextAreaRef>(null);

    useEffect(() => {
        setValue(content ?? '');
    }, [content, isEditing]);

    useEffect(() => {
        if (!isEditing) {
            return;
        }

        const textArea = textAreaRef.current
            ?.nativeElement as HTMLTextAreaElement;

        if (!textArea) {
            return;
        }

        textArea.focus();
        textArea.setSelectionRange(
            textArea.value.length,
            textArea.value.length,
        );
    }, [isEditing]);

    if (!content && !isEditing) {
        return null;
    }

    if (isEditing) {
        return (
            <div className={styles.editContainer}>
                <Input.TextArea
                    ref={textAreaRef}
                    autoFocus
                    autoSize={{ minRows: 1, maxRows: 6 }}
                    value={value}
                    onChange={(event) => setValue(event.target.value)}
                    onKeyDown={(event) => {
                        if (event.key === 'Escape') {
                            event.preventDefault();
                            onEditCancel?.();
                            return;
                        }
                        if (event.key === 'Enter' && !event.shiftKey) {
                            event.preventDefault();
                            onEditSave?.(value);
                        }
                    }}
                    className={styles.editInput}
                />
                <Space.Compact className={styles.actionButtonsContainer}>
                    <Button
                        type="text"
                        icon={<CloseOutlined />}
                        className={styles.actionButton}
                        onClick={() => onEditCancel?.()}
                    />
                    <Button
                        type="text"
                        icon={<SendOutlined />}
                        className={styles.actionButton}
                        onClick={() => onEditSave?.(value)}
                    />
                </Space.Compact>
            </div>
        );
    }

    return (
        <Typography.Text
            className={`${styles.text} ${
                isCurrentUser ? styles.textCurrent : ''
            }`}
        >
            {content}
        </Typography.Text>
    );
};
