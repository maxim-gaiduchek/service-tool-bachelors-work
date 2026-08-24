import React, { useEffect, useState } from 'react';

import { useQueryClient } from '@tanstack/react-query';
import { theme, UploadFile } from 'antd';

import { StretchedFlex } from 'components/containers';

import { useAppConfig } from 'features/app';

import { ChatDto } from 'features/domain/chat';
import {
    ChatMessage,
    MessageAttachmentDropOverlay,
    MessageInput,
    messageKeysFactory,
    MessagesContainer,
    MessageType,
} from 'features/domain/message';

import { ChatContainerTitle } from './ChatContainerTitle';

const MAX_ATTACHMENTS = 10;

interface ChatContainerProps {
    chat: ChatDto | undefined;
}

export const ChatContainer: React.FC<ChatContainerProps> = ({ chat }) => {
    const [userMessagesQueue, setUserMessagesQueue] = useState<ChatMessage[]>(
        [],
    );

    const [files, setFiles] = useState<UploadFile[]>([]);
    const [messageType, setMessageType] = useState<MessageType>();

    const queryClient = useQueryClient();

    const { appTheme } = useAppConfig();
    const { token } = theme.useToken();

    const handleNewUserMessage = (message: ChatMessage) => {
        setUserMessagesQueue((prev) => [...prev, message]);
    };

    useEffect(() => {
        if (chat?.id) {
            queryClient.invalidateQueries({
                queryKey: messageKeysFactory.chatsHistory(),
            });
        }
    }, [chat?.id, queryClient]);

    useEffect(() => {
        setUserMessagesQueue([]);
        setFiles([]);
        setMessageType(undefined);
    }, [chat?.id]);

    const handleFilesChange = (newFiles: UploadFile[]) => {
        const nextFiles = newFiles.slice(0, MAX_ATTACHMENTS);
        setFiles(newFiles.slice(0, MAX_ATTACHMENTS));
        if (nextFiles.length === 0) {
            setMessageType(undefined);
        }
    };

    const handleFilesAndTypeChange = (
        newFiles: UploadFile[],
        newMessageType: MessageType,
    ) => {
        const nextFiles = newFiles.slice(0, MAX_ATTACHMENTS);
        setFiles(nextFiles);
        setMessageType(newMessageType);
        if (nextFiles.length === 0) {
            setMessageType(undefined);
        } else {
            setMessageType(newMessageType);
        }
    };

    return (
        <StretchedFlex
            byHeight
            vertical
            style={{
                width: '70%',
                borderRadius: 16,
                backgroundImage: `url(/assets/bg-image-${appTheme}.png)`,
                border: `1px solid ${token.colorBorder}`,
                boxShadow: token.boxShadowSecondary,
            }}
        >
            <ChatContainerTitle chat={chat} />

            <MessageAttachmentDropOverlay
                files={files}
                messageType={messageType}
                onDrop={handleFilesAndTypeChange}
                maxAttachments={MAX_ATTACHMENTS}
            >
                <MessagesContainer
                    chat={chat}
                    userMessagesQueue={userMessagesQueue}
                />
            </MessageAttachmentDropOverlay>

            <MessageInput
                chatId={chat?.id}
                onNewUserMessage={handleNewUserMessage}
                files={files}
                messageType={messageType}
                maxAttachments={MAX_ATTACHMENTS}
                onFilesChange={handleFilesChange}
                onMessageTypeChange={setMessageType}
            />
        </StretchedFlex>
    );
};
