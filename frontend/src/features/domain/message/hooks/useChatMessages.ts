import { useCallback, useEffect, useMemo, useRef, useState } from 'react';

import { UUID } from 'node:crypto';

import {
    ChatMessage,
    getUnreadMessageId,
    groupMessagesByDate,
    mergeMessages,
    MessageDateGroup,
    MessageDto,
} from 'features/domain/message';

import { useChatHistory } from './useChatHistory';

interface UseChatMessagesProps {
    chatId?: UUID;
    userMessagesQueue: ChatMessage[];
}

export interface UseChatMessagesResult {
    messages: ChatMessage[];
    groups: MessageDateGroup[];

    unreadMessageId?: UUID;

    hasOlder: boolean;
    hasNewer: boolean;

    isLoading: boolean;
    isCurrentLoaded: boolean;
    isLoadingOlder: boolean;
    isLoadingNewer: boolean;
    isLoadingLatest: boolean;

    addMessage: (message: MessageDto) => void;

    loadOlder: () => Promise<void>;
    loadNewer: () => Promise<void>;
    loadLatest: () => Promise<void>;
}

export const useChatMessages = ({
    chatId,
    userMessagesQueue,
}: UseChatMessagesProps): UseChatMessagesResult => {
    const [messages, setMessages] = useState<ChatMessage[]>([]);
    const [loadedChatId, setLoadedChatId] = useState<UUID | undefined>();
    const [unreadMessageId, setUnreadMessageId] = useState<UUID | undefined>();

    const messagesRef = useRef<ChatMessage[]>([]);

    const {
        loadCurrent,
        loadOlder,
        loadNewer,
        loadLatest,
        hasOlder,
        hasNewer,
        isLoadingCurrent,
        isLoadingOlder,
        isLoadingNewer,
        isLoadingLatest,
    } = useChatHistory(chatId);

    const updateMessages = useCallback(
        (updater: (current: ChatMessage[]) => ChatMessage[]): void => {
            setMessages((current) => {
                const next = updater(current);
                messagesRef.current = next;
                return next;
            });
        },
        [],
    );

    useEffect(() => {
        if (!chatId) {
            messagesRef.current = [];
            setMessages([]);
            setLoadedChatId(undefined);
            return;
        }

        messagesRef.current = [];
        setMessages([]);
        setLoadedChatId(undefined);

        loadCurrent().then((currentMessages) => {
            messagesRef.current = currentMessages;
            setMessages(currentMessages);
            setLoadedChatId(chatId);
            setUnreadMessageId(getUnreadMessageId(currentMessages));
        });
    }, [chatId, loadCurrent]);

    useEffect(() => {
        if (userMessagesQueue.length === 0) {
            return;
        }
        updateMessages((current) => mergeMessages(current, userMessagesQueue));
    }, [updateMessages, userMessagesQueue]);

    const addMessage = useCallback((message: MessageDto) => {
        if (
            message.temporaryId &&
            messagesRef.current.some(
                (currentMessage) =>
                    currentMessage.temporaryId === message.temporaryId,
            )
        ) {
            return;
        }

        const next = mergeMessages(messagesRef.current, [message]);

        messagesRef.current = next;
        setMessages(next);
    }, []);

    const handleLoadOlder = useCallback(async () => {
        const olderMessages = await loadOlder();

        updateMessages((current) => mergeMessages(olderMessages, current));
    }, [loadOlder, updateMessages]);

    const handleLoadNewer = useCallback(async () => {
        const newerMessages = await loadNewer();

        updateMessages((current) => mergeMessages(current, newerMessages));
    }, [loadNewer, updateMessages]);

    const handleLoadLatest = useCallback(async () => {
        if (!hasNewer || isLoadingNewer) {
            return;
        }

        const latestMessages = await loadLatest();

        updateMessages((current) => mergeMessages(current, latestMessages));
    }, [hasNewer, isLoadingNewer, loadLatest, updateMessages]);

    const groups = useMemo(() => groupMessagesByDate(messages), [messages]);
    const isCurrentLoaded = loadedChatId === chatId;

    return {
        messages,
        groups,

        unreadMessageId,

        hasOlder,
        hasNewer,

        isLoading: isLoadingCurrent,
        isCurrentLoaded,
        isLoadingOlder,
        isLoadingNewer,
        isLoadingLatest,

        addMessage,

        loadOlder: handleLoadOlder,
        loadNewer: handleLoadNewer,
        loadLatest: handleLoadLatest,
    };
};
