import React from 'react';

import { ChatDto } from 'features/domain/chat';
import { useTranslation } from 'react-i18next';

import { StrongText } from 'components/text';

import { GroupChatTitle } from './GroupChatTitle';
import { PrivateChatTitle } from './PrivateChatTitle';
import { ServiceRequestChatTitle } from './ServiceRequestChatTitle';

interface ChatTitleProps {
    chat: ChatDto;
    fullInfo?: boolean;
}

export const ChatTitle: React.FC<ChatTitleProps> = ({
    chat,
    fullInfo = false,
}) => {
    const { t } = useTranslation('chats');

    if (chat.type === 'PRIVATE') {
        return <PrivateChatTitle chat={chat} />;
    }
    if (chat.type === 'GROUP') {
        return <GroupChatTitle chat={chat} />;
    }
    if (chat.type === 'SERVICE_REQUEST') {
        return <ServiceRequestChatTitle chat={chat} fullInfo={fullInfo} />;
    }
    return <StrongText>{t('nameWithId', { id: chat.id })}</StrongText>;
};
