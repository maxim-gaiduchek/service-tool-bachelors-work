import { ChatDto, ChatsSearchParams, getChatTitle } from 'features/domain/chat';
import { UserDto } from 'features/domain/user';
import { Lang } from 'features/lang';
import { TFunction } from 'i18next';

export const fetchOtherChatMemberUsers = (
    chat: ChatDto | undefined,
    userId: number | undefined,
) =>
    chat?.members
        .map(({ user: memberUser }) => memberUser)
        .filter(({ id: memberUserId }) => memberUserId !== userId);

export const isChatFiltered = (
    chat: ChatDto,
    filterParams?: ChatsSearchParams,
    user?: UserDto,
    lang?: Lang,
    t?: TFunction,
) => {
    if (filterParams?.ids && !filterParams.ids.includes(chat.id)) {
        return false;
    }

    if (filterParams?.types && !filterParams.types.includes(chat.type)) {
        return false;
    }

    if (
        filterParams?.closed !== undefined &&
        chat.closed !== filterParams.closed
    ) {
        return false;
    }

    if (filterParams?.title && user && lang && t) {
        const chatTitle = getChatTitle(chat, user, lang, t);
        if (
            !chatTitle
                ?.toLocaleLowerCase()
                .includes(filterParams.title.toLocaleLowerCase())
        ) {
            return false;
        }
    }
    return true;
};

export const filterChats = (
    chats: ChatDto[],
    filterParams: ChatsSearchParams | undefined = undefined,
) => chats.filter((chat) => isChatFiltered(chat, filterParams));
