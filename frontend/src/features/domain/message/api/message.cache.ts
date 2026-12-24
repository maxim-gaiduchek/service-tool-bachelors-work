import { InfiniteData, QueryClient } from '@tanstack/react-query';

import type { UUID } from 'features/common';

import {
    ChatHistoryPage,
    ChatHistoryPageParam,
    ChatMessage,
    compareMessages,
    hasLocalDocuments,
    isSameMessage,
    MessageDto,
} from 'features/domain/message';

import { messageKeysFactory } from './message.keys';

export type ChatHistoryData = InfiniteData<
    ChatHistoryPage,
    ChatHistoryPageParam
>;

type ChatHistoryUpdater = (
    data: ChatHistoryData,
) => ChatHistoryData | undefined;

const updateChatHistory = (
    queryClient: QueryClient,
    chatId: UUID,
    updater: ChatHistoryUpdater,
) =>
    queryClient.setQueryData<ChatHistoryData>(
        messageKeysFactory.chatHistory(chatId),
        (data) => (data ? (updater(data) ?? data) : data),
    );

const mapMessages = (
    data: ChatHistoryData,
    mapper: (message: ChatMessage) => ChatMessage | undefined,
): ChatHistoryData => ({
    ...data,
    pages: data.pages.map((page) => ({
        ...page,
        messages: page.messages
            .map(mapper)
            .filter((message): message is ChatMessage => !!message),
    })),
});

const mergeMessage = (
    current: ChatMessage,
    incoming: MessageDto,
): MessageDto => ({
    ...incoming,
    temporaryId: current.temporaryId ?? incoming.temporaryId,
    documents:
        current.type === 'MEDIA' && hasLocalDocuments(current)
            ? (current as MessageDto).documents
            : incoming.documents,
});

export const upsertChatMessage = (
    queryClient: QueryClient,
    chatId: UUID,
    message: ChatMessage,
) =>
    updateChatHistory(queryClient, chatId, (data) => {
        const exists = data.pages.some(({ messages }) =>
            messages.some((current) => isSameMessage(current, message)),
        );
        if (exists) {
            const updated = mapMessages(data, (current) => {
                if (!isSameMessage(current, message)) {
                    return current;
                }
                return 'id' in message
                    ? mergeMessage(current, message)
                    : message;
            });
            return {
                ...updated,
                pages: updated.pages.map((page) => ({
                    ...page,
                    messages: [...page.messages].sort(compareMessages),
                })),
            };
        }

        const lastPage = data.pages.at(-1);
        if (!lastPage || lastPage.hasNewer) {
            return undefined;
        }
        return {
            ...data,
            pages: [
                ...data.pages.slice(0, -1),
                {
                    ...lastPage,
                    messages: [...lastPage.messages, message].sort(
                        compareMessages,
                    ),
                },
            ],
        };
    });

export const updateChatMessage = (
    queryClient: QueryClient,
    chatId: UUID,
    messageId: UUID,
    update: Partial<MessageDto>,
) =>
    updateChatHistory(queryClient, chatId, (data) =>
        mapMessages(data, (current) =>
            'id' in current && current.id === messageId
                ? { ...current, ...update }
                : current,
        ),
    );

export const removeChatMessage = (
    queryClient: QueryClient,
    chatId: UUID,
    messageId: UUID,
) =>
    updateChatHistory(queryClient, chatId, (data) =>
        mapMessages(data, (current) =>
            'id' in current && current.id === messageId ? undefined : current,
        ),
    );
