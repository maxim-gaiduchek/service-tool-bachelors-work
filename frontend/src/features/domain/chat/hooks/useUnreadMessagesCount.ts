import { useMemo } from 'react';

import {
    ChatDto,
    countUnreadMessages,
    useUserChatsQuery,
} from 'features/domain/chat';

export const useUnreadMessagesCount = (
    predicate?: (chat: ChatDto) => boolean,
) => {
    const { data: chats } = useUserChatsQuery();
    return useMemo(
        () => countUnreadMessages(chats, predicate),
        [chats, predicate],
    );
};
