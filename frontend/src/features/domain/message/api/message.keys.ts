import { UUID } from 'node:crypto';

import { ChatHistoryType } from 'features/domain/chat';

export const messageKeysFactory = {
    all: () => ['messages'] as const,
    message: (id: number | undefined) => ['message', id] as const,
    chatsHistory: () => ['chat-history'] as const,
    chatHistory: (
        chatId: UUID,
        historyType: ChatHistoryType,
        offset: string | undefined,
    ) =>
        [
            ...messageKeysFactory.chatsHistory(),
            'chat',
            chatId,
            'historyType',
            historyType,
            'offset',
            offset,
        ] as const,
};
