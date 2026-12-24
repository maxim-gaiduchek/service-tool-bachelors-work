import { useUser } from 'features/auth';

import { ChatDto, fetchOtherChatMemberUsers } from 'features/domain/chat';

export const useOtherChatMemberUsers = (chat: ChatDto | undefined) => {
    const { user } = useUser();
    return fetchOtherChatMemberUsers(chat, user?.id);
};
