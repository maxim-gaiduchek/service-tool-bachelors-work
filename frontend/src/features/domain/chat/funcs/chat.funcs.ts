import { TFunction } from 'i18next';

import dayjs from 'features/dates';
import { Lang } from 'features/lang';

import { ChatDto, ChatsFilter, ChatsTab, ChatType } from 'features/domain/chat';
import { buildUserName, UserDto } from 'features/domain/user';

export const fetchOtherChatMemberUsers = (
    chat: ChatDto | undefined,
    userId: number | undefined,
) =>
    chat?.members
        .map(({ user: memberUser }) => memberUser)
        .filter(({ id: memberUserId }) => memberUserId !== userId) ?? [];

export const getChatTitle = (
    chat: ChatDto | undefined,
    user: UserDto | undefined,
    lang: Lang,
    t: TFunction,
): string | undefined => {
    if (!chat) {
        return undefined;
    }

    const { id, type, title, serviceRequest } = chat;

    if (type === 'GROUP') {
        return title || t('chats:type.GROUP.name');
    }
    if (type === 'SERVICE_REQUEST') {
        return serviceRequest
            ? t('serviceRequest:nameWithId', { id: serviceRequest.id })
            : t('serviceRequest:name_one');
    }
    if (type === 'PERSONAL') {
        const personalChatTitle = fetchOtherChatMemberUsers(chat, user?.id)
            .map((memberUser) => buildUserName(memberUser, lang))
            .join(', ');
        return personalChatTitle || t('chats:type.PERSONAL.name');
    }
    return t('chats:nameWithId', { id });
};

export const isChatInTab = (chat: ChatDto, tab: ChatsTab) => {
    if (tab === 'CLOSED') {
        return chat.closed;
    }
    if (chat.closed) {
        return false;
    }
    return tab === 'ALL' || chat.type === tab;
};

export const matchesChatsFilter = (
    chat: ChatDto,
    { tab, title }: ChatsFilter,
    chatTitle: string | undefined,
) => {
    if (!isChatInTab(chat, tab)) {
        return false;
    }
    if (!title) {
        return true;
    }
    return (
        chatTitle
            ?.toLocaleLowerCase()
            .includes(title.trim().toLocaleLowerCase()) ?? false
    );
};

const getChatActivityTime = ({ lastMessage, createdAt }: ChatDto) =>
    dayjs(lastMessage?.processedAt ?? createdAt).valueOf();

export const sortChatsByActivity = (chats: ChatDto[]) =>
    [...chats].sort((a, b) => getChatActivityTime(b) - getChatActivityTime(a));

export const countUnreadMessages = (
    chats: ChatDto[] | undefined,
    predicate: (chat: ChatDto) => boolean = () => true,
) =>
    chats
        ?.filter(predicate)
        .reduce((sum, { unread }) => sum + (unread ?? 0), 0) ?? 0;

export const getChatsTabs = (chats: ChatDto[] | undefined): ChatsTab[] => {
    const openChatTypes = new Set<ChatType>(
        chats?.filter(({ closed }) => !closed).map(({ type }) => type),
    );
    const typeTabs = openChatTypes.size > 1 ? [...openChatTypes] : [];
    return ['ALL', ...typeTabs, 'CLOSED'];
};
