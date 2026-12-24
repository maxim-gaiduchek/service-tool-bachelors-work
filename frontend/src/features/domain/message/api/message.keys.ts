import type { UUID } from 'features/common';

export const messageKeysFactory = {
    chatsHistory: () => ['chat-history'] as const,
    chatHistory: (chatId: UUID) =>
        [...messageKeysFactory.chatsHistory(), chatId] as const,
};
