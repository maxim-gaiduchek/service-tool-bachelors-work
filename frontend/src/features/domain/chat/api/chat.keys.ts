import { UUID } from 'node:crypto';

export const chatKeysFactory = {
    all: () => ['chats'] as const,
    userChats: (userId: number) =>
        [...chatKeysFactory.all(), 'user', userId] as const,
    chat: (id: UUID | undefined) => ['chat', id] as const,
    serviceRequestChat: (serviceRequestId: number | undefined) =>
        ['chat', 'service-request', serviceRequestId] as const,
};
