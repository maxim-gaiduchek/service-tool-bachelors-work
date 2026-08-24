import React from 'react';

import { ChatDto, useOtherChatMemberUsers } from 'features/domain/chat';
import { buildUserName } from 'features/domain/user';
import { useLanguageConfig } from 'features/lang';
import { useTranslation } from 'react-i18next';

import { StrongText } from 'components/text';

interface PrivateChatTitleProps {
    chat: ChatDto;
}

export const PrivateChatTitle: React.FC<PrivateChatTitleProps> = ({ chat }) => {
    const { t } = useTranslation('chats');
    const { lang } = useLanguageConfig();

    const otherMembers = useOtherChatMemberUsers(chat);

    if (!otherMembers?.length) {
        return <StrongText>{t('type.PRIVATE.name')}</StrongText>
    }

    const title = otherMembers
        ?.map((memberUser) => buildUserName(memberUser, lang))
        .join(', ');

    return <StrongText>{title}</StrongText>;
};
