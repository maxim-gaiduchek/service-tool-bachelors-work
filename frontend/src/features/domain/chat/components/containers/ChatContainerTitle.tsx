import React from 'react';

import { theme } from 'antd';
import { ChatDto } from 'features/domain/chat';

import { StretchedFlex } from 'components/containers';

import { ChatAvatar } from './ChatAvatar';
import { ChatTitle } from './ChatTitle';

interface ChatContainerTitleProps {
    chat: ChatDto | undefined;
}

export const ChatContainerTitle: React.FC<ChatContainerTitleProps> = ({
    chat,
}) => {
    const { token } = theme.useToken();
    if (!chat) {
        return null;
    }
    return (
        <StretchedFlex
            byWidth
            style={{
                background: token.colorBgBase,
                borderRadius: '16px 16px 0 0',
                borderBottom: `1px solid ${token.colorBorder}`,
                alignItems: 'center',
                padding: 12,
            }}
            gap={12}
        >
            <ChatAvatar chat={chat} />
            <ChatTitle chat={chat} fullInfo />
        </StretchedFlex>
    );
};
