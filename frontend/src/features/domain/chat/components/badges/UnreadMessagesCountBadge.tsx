import React from 'react';

import { Badge, BadgeProps } from 'antd';

import { ChatDto, useUnreadMessagesCount } from 'features/domain/chat';

export const UNREAD_MESSAGES_OVERFLOW_COUNT = 99;

interface UnreadMessagesCountBadgeProps extends Omit<BadgeProps, 'count'> {
    predicate?: (chat: ChatDto) => boolean;
}

export const UnreadMessagesCountBadge: React.FC<
    UnreadMessagesCountBadgeProps
> = ({ predicate, ...badgeProps }) => {
    const count = useUnreadMessagesCount(predicate);
    return (
        <Badge
            count={count}
            overflowCount={UNREAD_MESSAGES_OVERFLOW_COUNT}
            size="small"
            {...badgeProps}
        />
    );
};
