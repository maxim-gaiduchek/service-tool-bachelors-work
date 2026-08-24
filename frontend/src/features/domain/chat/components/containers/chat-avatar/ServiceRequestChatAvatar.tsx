import React, { useMemo } from 'react';

import { ToolOutlined } from '@ant-design/icons';
import { Avatar } from 'antd';
import { AvatarGroupProps } from 'antd/es/avatar/AvatarGroup';
import { useUser } from 'features/auth';
import { ChatDto } from 'features/domain/chat';
import { UserAvatar, UserAvatarProps } from 'features/domain/user';

interface ServiceRequestChatAvatarProps {
    chat: ChatDto;
    userAvatarProps?: Omit<UserAvatarProps, 'avatars'>;
    avatarGroupProps?: AvatarGroupProps;
}

export const ServiceRequestChatAvatar: React.FC<
    ServiceRequestChatAvatarProps
> = ({
    chat: { members, serviceRequest },
    userAvatarProps,
    avatarGroupProps,
}) => {
    const { user } = useUser();

    const contactPerson = serviceRequest?.createdByContactPerson;

    const users = useMemo(() => {
        const membersUsers = members.map(({ user: memberUser }) => memberUser);

        const otherUsers = membersUsers
            .filter(({ id }) => id !== contactPerson?.id)
            .sort((a, b) => a.id - b.id);

        if (user?.currentRole === 'ROLE_COMPANY_CONTACT_PERSON') {
            return contactPerson ? [...otherUsers, contactPerson] : otherUsers;
        }

        return contactPerson ? [contactPerson, ...otherUsers] : otherUsers;
    }, [members, contactPerson, user?.currentRole]);

    return (
        <Avatar.Group
            {...avatarGroupProps}
            max={{
                count: 2,
                ...avatarGroupProps?.max,
            }}
        >
            <Avatar icon={<ToolOutlined />} />
            {users.map(({ avatars, id }) => (
                <UserAvatar
                    key={`service-request-chat-user-avatar-${id}`}
                    avatars={avatars}
                    {...userAvatarProps}
                />
            ))}
        </Avatar.Group>
    );
};
