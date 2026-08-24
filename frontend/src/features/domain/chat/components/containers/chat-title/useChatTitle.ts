import { useUser } from 'features/auth';
import { ChatDto } from 'features/domain/chat';
import { buildUserName, UserDto } from 'features/domain/user';
import { Lang, useLanguageConfig } from 'features/lang';
import { TFunction } from 'i18next';
import { useTranslation } from 'react-i18next';

export const getChatTitle = (
    chat: ChatDto | undefined,
    user: UserDto | undefined,
    lang: Lang,
    t: TFunction,
): string | undefined => {
    if (!chat) {
        return undefined;
    }

    const { id, type, title, members, serviceRequest } = chat;

    if (type === 'GROUP') {
        return title;
    }
    if (type === 'SERVICE_REQUEST' && serviceRequest) {
        return t('serviceRequest:nameWithId', { id: serviceRequest.id });
    }
    if (type === 'SERVICE_REQUEST' && !serviceRequest) {
        return t('serviceRequest:name_one');
    }

    if (!user) {
        return undefined;
    }

    if (type === 'PRIVATE') {
        const privateChatTitle = members
            .map(({ user: memberUser }) => memberUser)
            .filter(({ id: memberUserId }) => memberUserId !== user.id)
            .map((memberUser) => buildUserName(memberUser, lang))
            .join(', ');
        return privateChatTitle ?? t('chats:type.PRIVATE.name');
    }
    return t('chats:nameWithId', { id });
};

export const useChatTitle = (chat: ChatDto | undefined) => {
    const { user } = useUser();
    const { lang } = useLanguageConfig();
    const { t } = useTranslation();

    return getChatTitle(chat, user, lang, t);
};
