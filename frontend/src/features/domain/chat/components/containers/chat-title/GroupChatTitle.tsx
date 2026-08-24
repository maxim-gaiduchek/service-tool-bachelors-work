import React from 'react';

import { ChatDto } from 'features/domain/chat';

import { StrongText } from 'components/text';

interface GroupChatTitleProps {
    chat: ChatDto;
}

export const GroupChatTitle: React.FC<GroupChatTitleProps> = ({
    chat: { title },
}) => <StrongText>{title}</StrongText>;
