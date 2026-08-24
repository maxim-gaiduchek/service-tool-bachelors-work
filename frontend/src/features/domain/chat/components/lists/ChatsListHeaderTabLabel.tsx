import React, { PropsWithChildren } from 'react';

import { Space, Typography } from 'antd';

import {
    UnreadMessagesCountBadge,
    UnreadMessagesCountBadgeProps,
} from 'features/domain/chat';

type ChatsListHeaderTabLabelProps = UnreadMessagesCountBadgeProps &
    PropsWithChildren;

export const ChatsListHeaderTabLabel: React.FC<
    ChatsListHeaderTabLabelProps
> = ({ children, ...badgeProps }) => (
    <Space>
        <Typography.Text
            style={{
                color: 'inherit',
                transition: 'inherit',
            }}
        >
            {children}
        </Typography.Text>
        <UnreadMessagesCountBadge {...badgeProps} />
    </Space>
);
