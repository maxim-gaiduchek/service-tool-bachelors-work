import React from 'react';

import { AvatarGroupProps } from 'antd/es/avatar/AvatarGroup';
import { ChatDto, useOtherChatMemberUsers } from 'features/domain/chat';
import { UserAvatar, UserAvatarProps } from 'features/domain/user';

interface PrivateChatAvatarProps {
    chat: ChatDto;
    userAvatarProps?: Omit<UserAvatarProps, 'avatars'>;
    avatarGroupProps?: AvatarGroupProps;
}

export const PrivateChatAvatar: React.FC<PrivateChatAvatarProps> = ({
    chat,
    userAvatarProps,
}) => {
    const otherMemberUsers = useOtherChatMemberUsers(chat);
    const otherMemberUser = otherMemberUsers?.[0];
    return (
        <UserAvatar {...userAvatarProps} avatars={otherMemberUser?.avatars} />
    );
};
