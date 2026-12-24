import React from 'react';

import type { UUID } from 'features/common';

import {
    ChatMessage,
    ChatMessageActions,
    getMessageKey,
    isPersistedMessage,
    NewChatCreatedMessage,
    UnreadDividerMessage,
    UserMessage,
} from 'features/domain/message';

import { StickyMessageDate } from './StickyMessageDate';

interface MessageDateBlockProps {
    date: string;
    messages: ChatMessage[];
    unreadMessageId?: UUID;
    chatCreated?: boolean;
    readOnly?: boolean;
    actions: ChatMessageActions;
}

export const MessageDateBlock: React.FC<MessageDateBlockProps> = ({
    date,
    messages,
    unreadMessageId,
    chatCreated = false,
    readOnly = false,
    actions,
}) => (
    <section>
        <StickyMessageDate date={date} />
        {chatCreated && <NewChatCreatedMessage />}
        {messages.map((message) => (
            <React.Fragment key={getMessageKey(message)}>
                {isPersistedMessage(message) &&
                    message.id === unreadMessageId && <UnreadDividerMessage />}
                <UserMessage
                    message={message}
                    readOnly={readOnly}
                    actions={actions}
                />
            </React.Fragment>
        ))}
    </section>
);
