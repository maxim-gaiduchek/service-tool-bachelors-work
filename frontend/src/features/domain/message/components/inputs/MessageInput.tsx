import React, { useMemo, useState } from 'react';

import { SendOutlined } from '@ant-design/icons';
import { Button, Input } from 'antd';
import { useTranslation } from 'react-i18next';

import { useApp } from 'components/antd';

import { useUser } from 'features/auth';
import type { UUID } from 'features/common';
import dayjs from 'features/dates';
import { useErrorHandler } from 'features/errors';
import { useWebsocket } from 'features/websocket';

import {
    ChatMessage,
    mapMessageDocumentsFilesToSendMessageDocuments,
    mapUploadFilesToMessageDocuments,
    MAX_MESSAGE_ATTACHMENTS,
    messageApi,
    MessageDocumentDto,
    MessageDto,
    SendMessageDto,
    uploadMessageDocuments,
    UseMessageAttachmentsResult,
} from 'features/domain/message';

import { MessageAttachments } from './message-input-attachments';
import { MessageAttachmentsOptionsButton } from './message-input-attachments-options-button';

import styles from './MessageInput.module.scss';

interface MessageInputProps {
    chatId: UUID;
    attachments: UseMessageAttachmentsResult;
    onSend: (message: ChatMessage) => Promise<void>;
}

const withLocalDocuments = (
    savedDocuments: MessageDocumentDto[] | undefined,
    localDocuments: MessageDocumentDto[],
) => {
    const localDocumentsById = new Map(
        localDocuments.map((document) => [document.temporaryId, document]),
    );
    return savedDocuments?.map((document) => {
        const localDocument =
            document.temporaryId &&
            localDocumentsById.get(document.temporaryId);
        if (!localDocument) {
            return document;
        }
        return {
            ...document,
            url: localDocument.url || document.url,
            posterUrl: localDocument.posterUrl || document.posterUrl,
            file: localDocument.file,
            posterFile: localDocument.posterFile,
        };
    });
};

export const MessageInput: React.FC<MessageInputProps> = ({
    chatId,
    attachments,
    onSend,
}) => {
    const {
        files,
        messageType,
        addFiles,
        changeFiles,
        clear: clearFiles,
    } = attachments;
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.input',
    });
    const { user } = useUser();
    const { publish } = useWebsocket();
    const { notification } = useApp();
    const { processError } = useErrorHandler();
    const isTouchDevice = useMemo(
        () => window.matchMedia('(pointer: coarse)').matches,
        [],
    );

    const [content, setContent] = useState('');
    const [isSending, setIsSending] = useState(false);

    const trimmedContent = content.trim();
    const canSend =
        !!user && !isSending && (!!trimmedContent || files.length > 0);

    const clear = () => {
        setContent('');
        clearFiles();
    };

    const sendText = (message: SendMessageDto) => {
        if (!publish('/app/chats/message.send', message)) {
            notification.error({
                key: 'chat-message-not-sent',
                title: t('notConnected'),
            });
            return;
        }
        onSend(message);
        clear();
    };

    const sendWithAttachments = async (message: SendMessageDto) => {
        setIsSending(true);
        try {
            const documents = await mapUploadFilesToMessageDocuments(
                files,
                messageType ?? 'FILE',
            );
            const savedMessage = await messageApi.save({
                ...message,
                documents:
                    mapMessageDocumentsFilesToSendMessageDocuments(documents),
            });
            const ownMessage: MessageDto = {
                ...savedMessage,
                temporaryId: savedMessage.id,
                processedAt: savedMessage.processedAt ?? message.processedAt,
                documents: withLocalDocuments(
                    savedMessage.documents,
                    documents,
                ),
            };
            await onSend(ownMessage);
            clear();
            uploadMessageDocuments(savedMessage.id, ownMessage.documents).catch(
                () =>
                    notification.error({
                        key: `chat-message-upload-${savedMessage.id}`,
                        title: t('uploadError'),
                    }),
            );
        } catch (error) {
            processError(error, { title: () => t('error') });
        } finally {
            setIsSending(false);
        }
    };

    const handleSend = () => {
        if (!canSend || !user) {
            return;
        }
        const message: SendMessageDto = {
            chat: { id: chatId },
            sender: { user },
            temporaryId: crypto.randomUUID(),
            processedAt: dayjs().toISOString(),
            processed: false,
            content: trimmedContent || undefined,
            type: files.length > 0 ? (messageType ?? 'FILE') : 'TEXT',
            seenBy: [user.id],
            seen: true,
        };
        if (files.length === 0) {
            sendText(message);
        } else {
            sendWithAttachments(message);
        }
    };

    return (
        <div className={styles.container}>
            <MessageAttachments
                files={files}
                messageType={messageType}
                onChange={changeFiles}
            />
            <div className={styles.inputRow}>
                <MessageAttachmentsOptionsButton
                    filesCount={files.length}
                    messageType={messageType}
                    maxAttachments={MAX_MESSAGE_ATTACHMENTS}
                    onAdd={addFiles}
                />
                <Input.TextArea
                    placeholder={t(
                        isTouchDevice ? 'placeholderShort' : 'placeholder',
                    )}
                    autoSize={{ minRows: 1, maxRows: 6 }}
                    value={content}
                    onChange={(event) => setContent(event.target.value)}
                    autoFocus={!isTouchDevice}
                    onKeyDown={(event) => {
                        if (
                            !isTouchDevice &&
                            event.key === 'Enter' &&
                            !event.shiftKey &&
                            !event.nativeEvent.isComposing
                        ) {
                            event.preventDefault();
                            handleSend();
                        }
                    }}
                    variant="borderless"
                    className={styles.textArea}
                />
                <Button
                    type="primary"
                    shape="circle"
                    icon={<SendOutlined />}
                    onClick={handleSend}
                    loading={isSending}
                    disabled={!canSend}
                    aria-label={t('send')}
                    className={styles.sendButton}
                />
            </div>
        </div>
    );
};
