import React from 'react';

import { LockOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import { ChatDto } from 'features/domain/chat';
import {
    MAX_MESSAGE_ATTACHMENTS,
    MessageAttachmentDropOverlay,
    MessageInput,
    MessagesContainer,
    useChatMessages,
    useMessageAttachments,
} from 'features/domain/message';

import styles from './ChatContainer.module.scss';

interface ChatConversationProps {
    chat: ChatDto;
}

export const ChatConversation: React.FC<ChatConversationProps> = ({
    chat,
}) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.input',
    });
    const chatMessages = useChatMessages(chat.id);
    const attachments = useMessageAttachments();

    return (
        <>
            <MessageAttachmentDropOverlay
                filesCount={attachments.files.length}
                messageType={attachments.messageType}
                onDrop={attachments.addFiles}
                maxAttachments={MAX_MESSAGE_ATTACHMENTS}
                disabled={chat.closed}
            >
                <MessagesContainer
                    chat={chat}
                    chatMessages={chatMessages}
                    readOnly={chat.closed}
                />
            </MessageAttachmentDropOverlay>
            {chat.closed ? (
                <div className={styles.closed}>
                    <LockOutlined />
                    {t('closed')}
                </div>
            ) : (
                <MessageInput
                    chatId={chat.id}
                    attachments={attachments}
                    onSend={chatMessages.addOwnMessage}
                />
            )}
        </>
    );
};
