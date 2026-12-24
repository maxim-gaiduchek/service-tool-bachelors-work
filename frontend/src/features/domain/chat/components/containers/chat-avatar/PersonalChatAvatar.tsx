import React from 'react';

import { AvatarGroupProps } from 'antd/es/avatar/AvatarGroup';

import { ChatDto, useOtherChatMemberUsers } from 'features/domain/chat';
import { UserAvatar, UserAvatarProps } from 'features/domain/user';

interface PersonalChatAvatarProps {
    chat: ChatDto;
    userAvatarProps?: Omit<UserAvatarProps, 'avatars'>;
    avatarGroupProps?: AvatarGroupProps;
}

export const PersonalChatAvatar: React.FC<PersonalChatAvatarProps> = ({
    chat,
    userAvatarProps,
}) => {
    const otherMemberUsers = useOtherChatMemberUsers(chat);
    const otherMemberUser = otherMemberUsers?.[0];
    return (
        <UserAvatar {...userAvatarProps} avatars={otherMemberUser?.avatars} />
    );
};
