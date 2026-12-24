import { QueryClient } from '@tanstack/react-query';

import { ChatDto } from 'features/domain/chat';

import { chatKeysFactory } from './chat.keys';

export const upsertUserChat = (
    queryClient: QueryClient,
    userId: number,
    chat: ChatDto,
) => {
    queryClient.setQueryData<ChatDto[]>(
        chatKeysFactory.userChats(userId),
        (chats) =>
            chats && [
                ...chats.filter((current) => current.id !== chat.id),
                chat,
            ],
    );
    if (chat.serviceRequestId) {
        queryClient.setQueryData(
            chatKeysFactory.serviceRequestChat(chat.serviceRequestId),
            chat,
        );
    }
};
