import React from 'react';

import { MessageOutlined } from '@ant-design/icons';
import { Avatar } from 'antd';
import { AvatarGroupProps } from 'antd/es/avatar/AvatarGroup';

import { ChatDto } from 'features/domain/chat';
import { UserAvatarProps } from 'features/domain/user';

import { GroupChatAvatar } from './GroupChatAvatar';
import { PersonalChatAvatar } from './PersonalChatAvatar';
import { ServiceRequestChatAvatar } from './ServiceRequestChatAvatar';

interface ChatsListItemAvatarProps {
    chat: ChatDto;
    userAvatarProps?: Omit<UserAvatarProps, 'avatars'>;
    avatarGroupProps?: AvatarGroupProps;
}

export const ChatAvatar: React.FC<ChatsListItemAvatarProps> = ({
    chat,
    userAvatarProps,
    avatarGroupProps: defaultAvatarGroupProps,
}) => {
    const avatarGroupProps: AvatarGroupProps = {
        ...defaultAvatarGroupProps,
        max: {
            ...defaultAvatarGroupProps?.max,
            popover: { open: false },
        },
    };
    if (chat.type === 'GROUP') {
        return (
            <GroupChatAvatar
                chat={chat}
                userAvatarProps={userAvatarProps}
                avatarGroupProps={avatarGroupProps}
            />
        );
    }
    if (chat.type === 'PERSONAL') {
        return (
            <PersonalChatAvatar
                chat={chat}
                userAvatarProps={userAvatarProps}
                avatarGroupProps={avatarGroupProps}
            />
        );
    }
    if (chat.type === 'SERVICE_REQUEST') {
        return (
            <ServiceRequestChatAvatar
                chat={chat}
                userAvatarProps={userAvatarProps}
                avatarGroupProps={avatarGroupProps}
            />
        );
    }
    return <Avatar icon={<MessageOutlined />} />;
};
