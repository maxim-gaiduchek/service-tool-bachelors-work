import React, { useState } from 'react';

import { SendOutlined } from '@ant-design/icons';
import { Button, Input, Space, theme } from 'antd';
import { useUser } from 'features/auth';
import { MessageDto } from 'features/domain/message';
import { useWebsocket } from 'features/websocket';
import { UUID } from 'node:crypto';
import { useTranslation } from 'react-i18next';

interface MessageInputProps {
    chatId: UUID | undefined;
    onNewUserMessage?: (message: MessageDto) => void;
}

export const MessageInput: React.FC<MessageInputProps> = ({
    chatId,
    onNewUserMessage,
}) => {
    const { user } = useUser();
    const { id: userId } = user!;

    const { publish } = useWebsocket();

    const [content, setContent] = useState<string>('');

    const { t } = useTranslation();
    const ns = 'chat.page.root.message.input';

    const { token } = theme.useToken();

    if (!chatId) {
        return null;
    }

    const onSend = () => {
        if (!chatId || !content || content.length === 0) {
            return;
        }
        const message: MessageDto = {
            chat: {
                id: chatId,
            },
            sender: {
                user: {
                    id: userId,
                },
            },
            temporaryId: crypto.randomUUID(),
            content: content.trim(),
            seenBy: [userId],
            seen: true,
        };
        onNewUserMessage?.(message);
        publish('/app/chats/message.send', message);
        setContent('');
    };

    return (
        <Space.Compact
            style={{
                width: '100%',
                borderTop: `1px solid ${token.colorBorder}`,
            }}
        >
            <Input.TextArea
                placeholder={t(`${ns}.placeholder`)}
                autoSize={{ minRows: 2, maxRows: 6 }}
                value={content}
                onChange={(e) => setContent(e.target.value)}
                autoFocus
                onKeyDown={(e) => {
                    if (e.key === 'Enter' && !e.shiftKey) {
                        e.preventDefault();
                        onSend();
                    }
                }}
                style={{
                    borderRadius: '0px 0px 0px 16px',
                    border: 'none',
                }}
            />
            <Button
                icon={<SendOutlined />}
                onClick={onSend}
                type="primary"
                disabled={!content || content.length === 0}
                style={{
                    borderRadius: '0px 0px 16px 0px',
                    border: 'none',
                    height: '100%',
                }}
            />
        </Space.Compact>
    );
};
