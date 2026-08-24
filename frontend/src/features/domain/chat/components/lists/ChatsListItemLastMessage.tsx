import React from 'react';

import { Typography } from 'antd';
import { useTranslation } from 'react-i18next';

import { ChatDto } from 'features/domain/chat';
import { useUserName } from 'features/domain/user';

interface ChatsListItemLastMessageProps {
    chat: ChatDto;
}

export const ChatsListItemLastMessage: React.FC<
    ChatsListItemLastMessageProps
> = ({ chat: { unread, lastMessage, type } }) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.list.item.lastMessage',
    });

    const { firstName, lastName } = lastMessage?.sender.user ?? {};
    const userName = useUserName({ firstName, lastName });

    const attachmentsCount = lastMessage?.documentsCount ?? 0;

    const attachments = attachmentsCount
        ? t('attachments', { count: attachmentsCount })
        : '';

    const messageText = lastMessage?.content ?? '';

    let messageContent;

    if (attachments && messageText) {
        messageContent = `${attachments} - ${messageText}`;
    } else if (attachments) {
        messageContent = attachments;
    } else if (messageText) {
        messageContent = messageText;
    } else {
        messageContent = t('noMessages');
    }

    const senderPrefix =
        lastMessage && userName && type !== 'PRIVATE' ? `${userName}: ` : '';

    const content = `${senderPrefix}${messageContent}`;

    return (
        <Typography.Text
            type={unread ? undefined : 'secondary'}
            ellipsis
            style={{ fontSize: 13 }}
        >
            {content}
        </Typography.Text>
    );
};
