import React from 'react';

import { Typography } from 'antd';
import { ChatDto } from 'features/domain/chat';
import { useTranslation } from 'react-i18next';

interface ChatsListItemLastMessageProps {
    chat: ChatDto;
}

export const ChatsListItemLastMessage: React.FC<
    ChatsListItemLastMessageProps
> = ({ chat }) => {
    const { t } = useTranslation();
    const ns = 'chat.page.root.list.item.lastMessage';

    // TODO refactor later
    const { unread, lastMessage } = chat;
    return (
        <Typography.Text
            type={unread ? undefined : 'secondary'}
            ellipsis
            style={{ fontSize: 13 }}
        >
            {lastMessage?.content ?? t(`${ns}.noMessages`)}
        </Typography.Text>
    );
};
