import React from 'react';

import { EntityBadge, StrongText } from 'components/text';

import { useUser } from 'features/auth';

import { ChatDto, fetchOtherChatMemberUsers } from 'features/domain/chat';

import { ServiceRequestChatTitle } from './ServiceRequestChatTitle';
import { useChatTitle } from './useChatTitle';

interface ChatTitleProps {
    chat: ChatDto;
    fullInfo?: boolean;
}

export const ChatTitle: React.FC<ChatTitleProps> = ({
    chat,
    fullInfo = false,
}) => {
    const { user } = useUser();
    const title = useChatTitle(chat);

    if (chat.type === 'SERVICE_REQUEST') {
        return <ServiceRequestChatTitle chat={chat} fullInfo={fullInfo} />;
    }
    if (chat.type === 'PERSONAL') {
        const otherMemberUsers = fetchOtherChatMemberUsers(chat, user?.id);
        const deleted =
            otherMemberUsers.length > 0 &&
            otherMemberUsers.every((memberUser) => memberUser.deleted);
        if (deleted) {
            return (
                <EntityBadge deleted strong ellipsis>
                    {title}
                </EntityBadge>
            );
        }
    }
    return <StrongText>{title}</StrongText>;
};
