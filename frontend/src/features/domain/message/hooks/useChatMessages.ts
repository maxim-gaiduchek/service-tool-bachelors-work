import { useCallback, useEffect, useMemo, useRef } from 'react';

import { useQueryClient } from '@tanstack/react-query';

import { useUser } from 'features/auth';
import { type UUID, UuidDto } from 'features/common';
import dayjs from 'features/dates';
import { useMessagesSubscription, useWebsocket } from 'features/websocket';

import {
    buildLatestChatHistoryParam,
    buildMessageNeighbourhoodParam,
    ChatHistoryData,
    ChatMessage,
    ChatMessageActions,
    EditMessageDto,
    fetchChatHistoryPage,
    flattenChatHistoryPages,
    groupMessagesByDate,
    hasLocalDocuments,
    isPersistedMessage,
    MessageDto,
    messageKeysFactory,
    removeChatMessage,
    updateChatMessage,
    upsertChatMessage,
    useChatHistoryQuery,
} from 'features/domain/message';

export const useChatMessages = (chatId: UUID) => {
    const queryClient = useQueryClient();
    const { user } = useUser();
    const { publish, connectionId } = useWebsocket();

    const {
        data,
        isPending,
        hasPreviousPage: hasOlder,
        hasNextPage: hasNewer,
        isFetchingPreviousPage: isLoadingOlder,
        isFetchingNextPage: isLoadingNewer,
        fetchPreviousPage,
        fetchNextPage,
    } = useChatHistoryQuery(chatId);

    const messages = useMemo(
        () => flattenChatHistoryPages(data?.pages),
        [data],
    );
    const groups = useMemo(() => groupMessagesByDate(messages), [messages]);
    const unreadMessageId = data?.pages.find(
        (page) => page.unreadMessageId,
    )?.unreadMessageId;

    const queryKey = useMemo(
        () => messageKeysFactory.chatHistory(chatId),
        [chatId],
    );

    const jumpToLatest = useCallback(async () => {
        await queryClient.cancelQueries({ queryKey });
        const latestParam = buildLatestChatHistoryParam();
        const page = await fetchChatHistoryPage(chatId, latestParam);
        queryClient.setQueryData<ChatHistoryData>(queryKey, {
            pages: [page],
            pageParams: [latestParam],
        });
    }, [chatId, queryClient, queryKey]);

    useMessagesSubscription((message) => {
        if (message.chat.id !== chatId) {
            return;
        }
        switch (message.actionType) {
            case 'SEND':
                upsertChatMessage(queryClient, chatId, {
                    ...message,
                    receivedAt: Date.now(),
                });
                break;
            case 'EDIT':
                updateChatMessage(queryClient, chatId, message.id, {
                    content: message.content,
                    editedAt: message.editedAt,
                });
                break;
            case 'SEEN':
                updateChatMessage(queryClient, chatId, message.id, {
                    seenBy: message.seenBy,
                });
                break;
            case 'DELETE':
                removeChatMessage(queryClient, chatId, message.id);
                break;
            default:
        }
    });

    useEffect(() => {
        if (connectionId > 1) {
            queryClient.resetQueries({ queryKey });
        }
    }, [connectionId, queryClient, queryKey]);

    const addOwnMessage = useCallback(
        async (message: ChatMessage) => {
            if (hasNewer) {
                await jumpToLatest();
            }
            upsertChatMessage(queryClient, chatId, message);
        },
        [chatId, hasNewer, jumpToLatest, queryClient],
    );

    const requestedSeenRef = useRef(new Set<UUID>());
    const pendingSeenRef = useRef(new Set<UUID>());

    const publishSeen = useCallback(
        (messageId: UUID) => {
            if (!user) {
                return;
            }
            const seenMessage: UuidDto = { id: messageId };
            if (!publish('/app/chats/message.seen', seenMessage)) {
                return;
            }
            requestedSeenRef.current.add(messageId);
            const current = messages.find(
                (message): message is MessageDto =>
                    isPersistedMessage(message) && message.id === messageId,
            );
            updateChatMessage(queryClient, chatId, messageId, {
                seen: true,
                seenBy: [...(current?.seenBy ?? []), user.id],
            });
        },
        [chatId, messages, publish, queryClient, user],
    );

    const markSeen = useCallback(
        (message: ChatMessage) => {
            if (
                !user ||
                !isPersistedMessage(message) ||
                !message.processed ||
                message.sender.user.id === user.id ||
                message.seen ||
                message.seenBy?.includes(user.id) ||
                requestedSeenRef.current.has(message.id)
            ) {
                return;
            }
            if (document.visibilityState === 'visible') {
                publishSeen(message.id);
            } else {
                pendingSeenRef.current.add(message.id);
            }
        },
        [publishSeen, user],
    );

    useEffect(() => {
        const handleVisibilityChange = () => {
            if (document.visibilityState !== 'visible') {
                return;
            }
            pendingSeenRef.current.forEach(publishSeen);
            pendingSeenRef.current.clear();
        };
        document.addEventListener('visibilitychange', handleVisibilityChange);
        return () =>
            document.removeEventListener(
                'visibilitychange',
                handleVisibilityChange,
            );
    }, [publishSeen]);

    const editMessage = useCallback(
        (message: MessageDto, content: string | undefined) => {
            const editedMessage: EditMessageDto = { id: message.id, content };
            if (!publish('/app/chats/message.edit', editedMessage)) {
                return false;
            }
            updateChatMessage(queryClient, chatId, message.id, {
                content,
                editedAt: dayjs().toISOString(),
            });
            return true;
        },
        [chatId, publish, queryClient],
    );

    const deleteMessage = useCallback(
        (message: MessageDto) => {
            const deletedMessage: UuidDto = { id: message.id };
            return publish('/app/chats/message.delete', deletedMessage);
        },
        [publish],
    );

    const refreshingRef = useRef(new Map<UUID, Promise<MessageDto[]>>());

    const refreshDocuments = useCallback(
        async (message: MessageDto) => {
            let request = refreshingRef.current.get(message.id);
            if (!request) {
                request = fetchChatHistoryPage(
                    chatId,
                    buildMessageNeighbourhoodParam(message),
                )
                    .then(({ messages: freshMessages }) =>
                        freshMessages.filter(isPersistedMessage),
                    )
                    .finally(() => refreshingRef.current.delete(message.id));
                refreshingRef.current.set(message.id, request);
            }
            const freshMessages = await request;
            freshMessages.forEach((freshMessage) => {
                const current = messages.find(
                    (cached) =>
                        isPersistedMessage(cached) &&
                        cached.id === freshMessage.id,
                );
                if (current && !hasLocalDocuments(current)) {
                    updateChatMessage(queryClient, chatId, freshMessage.id, {
                        documents: freshMessage.documents,
                        receivedAt: freshMessage.receivedAt,
                    });
                }
            });
            return freshMessages.find(({ id }) => id === message.id);
        },
        [chatId, messages, queryClient],
    );

    const actions = useMemo<ChatMessageActions>(
        () => ({
            markSeen,
            editMessage,
            deleteMessage,
            refreshDocuments,
        }),
        [deleteMessage, editMessage, markSeen, refreshDocuments],
    );

    return {
        messages,
        groups,
        unreadMessageId,

        isLoading: isPending,
        hasOlder,
        hasNewer,
        isLoadingOlder,
        isLoadingNewer,

        loadOlder: fetchPreviousPage,
        loadNewer: fetchNextPage,
        jumpToLatest,

        addOwnMessage,
        actions,
    };
};

export type UseChatMessagesResult = ReturnType<typeof useChatMessages>;
