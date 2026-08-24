import React, { useCallback, useEffect, useId, useMemo, useState } from 'react';

import { Badge, BadgeProps } from 'antd';
import { UUID } from 'node:crypto';

import { useUser } from 'features/auth';
import { useChatsSubscription } from 'features/websocket';

import {
    ChatDto,
    ChatsSearchParams,
    isChatFiltered,
    useUserChatsQuery,
} from 'features/domain/chat';

export interface UnreadMessagesCountBadgeProps extends BadgeProps {
    key?: React.Key;
    filterParams?: ChatsSearchParams;
}

export const useUnreadMessagesCountBadgeProps = ({
    key,
    filterParams,
    ...badgeProps
}: UnreadMessagesCountBadgeProps): BadgeProps => {
    const { user } = useUser();
    const { id: userId } = user!;

    const { data: chats } = useUserChatsQuery(userId);

    const [unreadCounts, setUnreadCounts] = useState<
        Map<UUID, number | undefined>
    >(new Map());

    const isChatMatched = useCallback(
        (chat: ChatDto) => isChatFiltered(chat, filterParams),
        [filterParams],
    );

    useEffect(() => {
        if (!chats) {
            return;
        }
        const chatsToUnreadMap = new Map(
            chats.filter(isChatMatched).map(({ id, unread }) => [id, unread]),
        );
        setUnreadCounts(chatsToUnreadMap);
    }, [chats, isChatMatched]);

    const id = useId();

    useChatsSubscription({
        key: `chats-users-${userId}-unread-counter-badge-${key ?? id}`,
        userId,
        onUpdate: (chat) => {
            setUnreadCounts((current) => {
                const next = new Map(current);
                if (isChatMatched(chat)) {
                    next.set(chat.id, chat.unread);
                } else {
                    next.delete(chat.id);
                }
                return next;
            });
        },
    });

    const unreadCountSum = useMemo(
        () =>
            Array.from(unreadCounts.values())
                .filter(
                    (unreadCount): unreadCount is number =>
                        typeof unreadCount === 'number',
                )
                .reduce((sum, unreadCount) => sum + unreadCount, 0),
        [unreadCounts],
    );

    return {
        count: unreadCountSum,
        overflowCount: 99,
        size: 'small',
        ...badgeProps,
    };
};

export const UnreadMessagesCountBadge: React.FC<
    UnreadMessagesCountBadgeProps
> = (props) => {
    const badgeProps = useUnreadMessagesCountBadgeProps(props);
    return <Badge {...badgeProps} />;
};
