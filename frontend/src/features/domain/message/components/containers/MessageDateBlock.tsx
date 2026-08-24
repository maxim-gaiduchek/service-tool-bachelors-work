import React, { PropsWithChildren } from 'react';

import { UUID } from 'node:crypto';

import { StretchedFlex } from 'components/containers';

import {
    MessageDateGroup,
    UnreadDividerMessage,
    UserMessage,
} from 'features/domain/message';

import { StickyMessageDate } from './StickyMessageDate';

interface MessageDateBlockProps extends PropsWithChildren {
    date: string;
    messages?: MessageDateGroup['messages'];
    unreadMessageId?: UUID;
    preChildren?: React.ReactNode;
}

export const MessageDateBlock: React.FC<MessageDateBlockProps> = ({
    date,
    messages,
    unreadMessageId,
    preChildren,
    children,
}) => (
    <StretchedFlex vertical byWidth>
        <StickyMessageDate date={date} />
        {preChildren}
        {messages?.map((message) => {
            const messageId = 'id' in message ? message.id : undefined;
            return (
                <React.Fragment key={message.temporaryId ?? messageId}>
                    {unreadMessageId && messageId === unreadMessageId && (
                        <UnreadDividerMessage />
                    )}
                    <UserMessage message={message} />
                </React.Fragment>
            );
        })}
        {children}
    </StretchedFlex>
);
