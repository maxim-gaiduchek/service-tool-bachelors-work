import { useTranslation } from 'react-i18next';

import { useUser } from 'features/auth';
import { useLanguageConfig } from 'features/lang';

import { ChatDto, getChatTitle } from 'features/domain/chat';

export const useChatTitle = (chat: ChatDto | undefined) => {
    const { user } = useUser();
    const { lang } = useLanguageConfig();
    const { t } = useTranslation();

    return getChatTitle(chat, user, lang, t);
};
