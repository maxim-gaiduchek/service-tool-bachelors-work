import React, { useState } from 'react';

import { SendOutlined } from '@ant-design/icons';
import type { UploadFile } from 'antd';
import { Button, Flex, Input, Space, theme } from 'antd';
import type { UUID } from 'node:crypto';
import { useTranslation } from 'react-i18next';

import { useApp } from 'components/antd';

import { useUser } from 'features/auth';
import dayjs from 'features/dates';
import { useWebsocket } from 'features/websocket';

import {
    ChatMessage,
    mapMessageDocumentsFilesToSendMessageDocuments,
    mapUploadFilesToMessageDocuments,
    messageApi,
    MessageDto,
    MessageType,
    SendMessageDto,
} from 'features/domain/message';

import { MessageAttachments } from './message-input-attachments';
import { MessageAttachmentsOptionsButton } from './message-input-attachments-options-button';

interface MessageInputProps {
    chatId: UUID | undefined;
    onNewUserMessage?: (message: ChatMessage) => void;

    files: UploadFile[];
    messageType?: MessageType;

    maxAttachments?: number;
    onFilesChange: (files: UploadFile[]) => void;
    onMessageTypeChange: (messageType?: MessageType) => void;
}

export const MessageInput: React.FC<MessageInputProps> = ({
    chatId,
    onNewUserMessage,
    files,
    messageType,
    maxAttachments,
    onFilesChange,
    onMessageTypeChange,
}) => {
    const { user } = useUser();
    const { publish } = useWebsocket();

    const [content, setContent] = useState('');
    const [isSending, setIsSending] = useState(false);

    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.input',
    });
    const { notification } = useApp();

    const { token } = theme.useToken();

    if (!chatId || !user) {
        return null;
    }

    const handleFilesChange = (newFiles: UploadFile[]) => {
        onFilesChange(newFiles);

        if (newFiles.length === 0) {
            onMessageTypeChange(undefined);
        }
    };

    const handleFilesAndTypeChange = (
        newFiles: UploadFile[],
        newMessageType: MessageType,
    ) => {
        onFilesChange(newFiles);
        onMessageTypeChange(newMessageType);
    };

    const onSend = async () => {
        if (isSending || (!content.trim() && files.length === 0)) {
            return;
        }

        const temporaryId = crypto.randomUUID();

        const message: SendMessageDto = {
            chat: {
                id: chatId,
            },
            sender: {
                user,
            },
            temporaryId,
            processedAt: dayjs().toISOString(),
            processed: false,
            content: content.trim() || undefined,
            type: messageType ?? 'TEXT',
            seenBy: [user.id],
            seen: true,
        };

        if (files.length === 0) {
            publish('/app/chats/message.send', message);
            onNewUserMessage?.(message);

            setContent('');
            onFilesChange([]);
            onMessageTypeChange(undefined);

            return;
        }

        setIsSending(true);

        try {
            const documents = await mapUploadFilesToMessageDocuments(
                files,
                messageType === 'IMAGE' ? 'IMAGE' : 'DOCUMENT',
            );
            const documentToTemporaryIdMap = new Map(
                documents.map((document) => [document.temporaryId, document]),
            );
            const sendDocuments =
                mapMessageDocumentsFilesToSendMessageDocuments(documents);

            const savedMessage = await messageApi.save({
                ...message,
                documents: sendDocuments,
            });

            onNewUserMessage?.({
                ...savedMessage,
                temporaryId: savedMessage.id,
                documents: savedMessage.documents?.map((document) => ({
                    ...document,
                    url: document.temporaryId
                        ? documentToTemporaryIdMap.get(document.temporaryId)
                              ?.url
                        : undefined,
                    file: document.temporaryId
                        ? documentToTemporaryIdMap.get(document.temporaryId)
                              ?.file
                        : undefined,
                })),
                processedAt: dayjs().toISOString(),
            } as MessageDto);

            setContent('');
            onFilesChange([]);
            onMessageTypeChange(undefined);
        } catch {
            notification.error({ title: t('error') });
        } finally {
            setIsSending(false);
        }
    };

    return (
        <Flex vertical>
            <MessageAttachments
                files={files}
                onChange={handleFilesChange}
                maxAttachments={maxAttachments}
            />

            <Space.Compact
                style={{
                    width: '100%',
                    borderTop: `1px solid ${token.colorBorder}`,
                }}
            >
                <MessageAttachmentsOptionsButton
                    files={files}
                    messageType={messageType}
                    onChange={handleFilesAndTypeChange}
                />

                <Input.TextArea
                    placeholder={t('placeholder')}
                    autoSize={{ minRows: 2, maxRows: 6 }}
                    value={content}
                    onChange={(event) => setContent(event.target.value)}
                    autoFocus
                    onKeyDown={(event) => {
                        if (event.key === 'Enter' && !event.shiftKey) {
                            event.preventDefault();
                            onSend();
                        }
                    }}
                    style={{
                        border: 'none',
                    }}
                />

                <Button
                    icon={<SendOutlined />}
                    onClick={onSend}
                    type="primary"
                    loading={isSending}
                    disabled={
                        isSending || (!content.trim() && files.length === 0)
                    }
                    style={{
                        borderRadius: '0 0 16px 0',
                        border: 'none',
                        height: '100%',
                    }}
                />
            </Space.Compact>
        </Flex>
    );
};
