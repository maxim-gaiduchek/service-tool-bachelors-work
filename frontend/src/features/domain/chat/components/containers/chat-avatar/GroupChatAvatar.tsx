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
    const userAvatars = members
        .map(({ user }) => user)
        .sort((a, b) => a.id - b.id)
        .map(({ avatars }) => avatars);

    if (userAvatars.length === 0) {
        return <Avatar icon={<TeamOutlined />} />;
    }
    return (
        <Avatar.Group
            {...avatarGroupProps}
            max={{
                count: 2,
                popover: {
                    trigger: 'click',
                    ...avatarGroupProps?.max?.popover,
                },
                ...avatarGroupProps?.max,
            }}
        >
            {userAvatars.map((avatars) => (
                <UserAvatar avatars={avatars} {...userAvatarProps} />
            ))}
        </Avatar.Group>
    );
};
