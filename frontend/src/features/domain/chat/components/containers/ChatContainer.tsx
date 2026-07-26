import React, { useEffect, useState } from 'react';

import { useQueryClient } from '@tanstack/react-query';
import { theme } from 'antd';
import { useAppConfig } from 'features/app';
import { ChatDto } from 'features/domain/chat';
import {
    MessageDto,
    MessageInput,
    messageKeysFactory,
    MessagesContainer,
} from 'features/domain/message';

import { StretchedFlex } from 'components/containers';

import { ChatContainerTitle } from './ChatContainerTitle';

interface ChatContainerProps {
    chat: ChatDto | undefined;
}

export const ChatContainer: React.FC<ChatContainerProps> = ({ chat }) => {
    const [userMessage, setUserMessage] = useState<MessageDto | undefined>(
        undefined,
    );
    const queryClient = useQueryClient();

    const { appTheme } = useAppConfig();
    const { token } = theme.useToken();

    useEffect(() => {
        if (chat?.id) {
            queryClient.invalidateQueries({
                queryKey: messageKeysFactory.chatsHistory(),
            });
        }
    }, [chat?.id, queryClient]);

    return (
        <StretchedFlex
            byHeight
            vertical
            style={{
                borderRadius: 16,
                backgroundImage: `url(/assets/bg-image-${appTheme}.png)`,
                border: `1px solid ${token.colorBorder}`,
                boxShadow: token.boxShadowSecondary,
                width: '70%',
            }}
        >
            <ChatContainerTitle chat={chat} />
            <MessagesContainer chatId={chat?.id} newUserMessage={userMessage} />
            <MessageInput chatId={chat?.id} onNewUserMessage={setUserMessage} />
        </StretchedFlex>
    );
};
