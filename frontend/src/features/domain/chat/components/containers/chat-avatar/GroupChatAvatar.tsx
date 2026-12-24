import React from 'react';

import { TeamOutlined } from '@ant-design/icons';
import { Avatar } from 'antd';
import { AvatarGroupProps } from 'antd/es/avatar/AvatarGroup';

import { ChatDto } from 'features/domain/chat';
import { UserAvatar, UserAvatarProps } from 'features/domain/user';

interface GroupChatAvatarProps {
    chat: ChatDto;
    userAvatarProps?: Omit<UserAvatarProps, 'avatars'>;
    avatarGroupProps?: AvatarGroupProps;
}

export const GroupChatAvatar: React.FC<GroupChatAvatarProps> = ({
    chat: { members },
    userAvatarProps,
    avatarGroupProps,
}) => {
    const users = members
        .map(({ user }) => user)
        .sort((a, b) => a.id - b.id);

    if (users.length === 0) {
        return <Avatar icon={<TeamOutlined />} />;
    }
    return (
        <Avatar.Group
            {...avatarGroupProps}
            max={{
                count: 2,
                ...avatarGroupProps?.max,
                popover: {
                    trigger: 'click',
                    ...avatarGroupProps?.max?.popover,
                },
            }}
        >
            {users.map(({ id, avatars }) => (
                <UserAvatar key={id} avatars={avatars} {...userAvatarProps} />
            ))}
        </Avatar.Group>
    );
};
