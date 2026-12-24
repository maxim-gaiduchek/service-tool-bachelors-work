import React from 'react';

import { useTranslation } from 'react-i18next';

import { joinClassNames } from 'utils/class-names';

import { useUser } from 'features/auth';

import { ChatDto } from 'features/domain/chat';
import { useUserName } from 'features/domain/user';

import styles from './ChatsList.module.scss';

interface ChatsListItemLastMessageProps {
    chat: ChatDto;
}

export const ChatsListItemLastMessage: React.FC<
    ChatsListItemLastMessageProps
> = ({ chat: { unread, lastMessage, type } }) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.list.item.lastMessage',
    });
    const { user } = useUser();

    const sender = lastMessage?.sender.user;
    const senderName = useUserName(sender);

    if (!lastMessage) {
        return (
            <span className={styles.lastMessage}>{t('noMessages')}</span>
        );
    }

    const attachmentsCount = lastMessage.documentsCount ?? 0;
    const parts = [
        attachmentsCount > 0 && t('attachments', { count: attachmentsCount }),
        lastMessage.content,
    ].filter(Boolean);

    let senderPrefix: string | undefined;
    if (sender?.id === user?.id) {
        senderPrefix = t('you');
    } else if (type !== 'PERSONAL') {
        senderPrefix = senderName;
    }

    return (
        <span
            className={joinClassNames(
                styles.lastMessage,
                !!unread && styles.lastMessageUnread,
            )}
        >
            {senderPrefix && (
                <span className={styles.lastMessageSender}>
                    {t('sender', { name: senderPrefix })}
                </span>
            )}
            {parts.join(' · ')}
        </span>
    );
};
