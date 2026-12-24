import React from 'react';

import { Badge } from 'antd';
import { PATHS } from 'app/router/paths';
import { Link } from 'react-router-dom';

import { joinClassNames } from 'utils/class-names';

import dayjs from 'features/dates';

import {
    ChatAvatar,
    ChatDto,
    ChatTitle,
    UNREAD_MESSAGES_OVERFLOW_COUNT,
} from 'features/domain/chat';

import { ChatsListItemLastMessage } from './ChatsListItemLastMessage';

import styles from './ChatsList.module.scss';

const formatLastMessageTime = (date: string | undefined) => {
    if (!date) {
        return undefined;
    }
    const value = dayjs(date);
    return value.isSame(dayjs(), 'day') ? value.format('LT') : value.format('L');
};

interface ChatsListItemProps {
    chat: ChatDto;
    active?: boolean;
    replace?: boolean;
}

export const ChatsListItem: React.FC<ChatsListItemProps> = ({
    chat,
    active = false,
    replace = false,
}) => {
    const { id, unread, lastMessage } = chat;
    return (
        <Link
            to={PATHS.COMMUNICATIONS.CHATS.DETAIL(id)}
            state={{ openedFromChats: true }}
            replace={replace}
            aria-current={active ? 'page' : undefined}
            className={joinClassNames(styles.item, active && styles.itemActive)}
        >
            <span className={styles.itemAvatar}>
                <ChatAvatar
                    chat={chat}
                    avatarGroupProps={{ max: { popover: { open: false } } }}
                />
            </span>
            <span className={styles.itemContent}>
                <ChatTitle chat={chat} />
                <ChatsListItemLastMessage chat={chat} />
            </span>
            <span className={styles.itemMeta}>
                <span className={styles.itemTime}>
                    {formatLastMessageTime(lastMessage?.processedAt)}
                </span>
                <Badge
                    count={unread}
                    overflowCount={UNREAD_MESSAGES_OVERFLOW_COUNT}
                    size="small"
                />
            </span>
        </Link>
    );
};
