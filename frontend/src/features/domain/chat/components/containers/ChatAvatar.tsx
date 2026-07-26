import React from 'react';

import {ToolOutlined} from "@ant-design/icons";
import { useUser } from 'features/auth';
import { ChatDto } from 'features/domain/chat';
import { UserAvatar, UserAvatarProps } from 'features/domain/user';

interface ChatsListItemAvatarProps extends Omit<UserAvatarProps, 'avatars'> {
    chat: ChatDto;
}

export const ChatAvatar: React.FC<ChatsListItemAvatarProps> = ({
    chat,
    ...userAvatarProps
}) => {
    const { user } = useUser();
    const { id: userId } = user!;

    if (chat.type === 'GROUP') {
        return <UserAvatar {...userAvatarProps} />;
    }
    if (chat.type === 'SERVICE_REQUEST' && chat.serviceRequest) {
        const { createdByContactPerson: contactPerson } = chat.serviceRequest;
        if (userId === contactPerson.id) {
            return <UserAvatar {...userAvatarProps} icon={<ToolOutlined />} />;
        }
        return (
            <UserAvatar {...userAvatarProps} avatars={contactPerson.avatars} />
        );
    }
    const otherMember = chat.members.find(
        (member) => member.user.id !== userId,
    );
    return (
        <UserAvatar {...userAvatarProps} avatars={otherMember?.user.avatars} />
    );
};
