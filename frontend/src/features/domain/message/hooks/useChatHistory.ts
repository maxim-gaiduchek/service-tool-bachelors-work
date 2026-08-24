import { useCallback, useEffect, useState } from 'react';

import { useQueryClient } from '@tanstack/react-query';
import { UUID } from 'node:crypto';

import dayjs from 'features/dates';

import { ChatHistoryType } from 'features/domain/chat';
import { messageApi, MessageDto, messageKeysFactory, } from 'features/domain/message';

export interface UseChatHistoryResult {
    loadCurrent: () => Promise<MessageDto[]>;
    loadOlder: () => Promise<MessageDto[]>;
    loadNewer: () => Promise<MessageDto[]>;
    loadLatest: () => Promise<MessageDto[]>;

    hasOlder: boolean;
    hasNewer: boolean;

    isLoadingCurrent: boolean;
    isLoadingOlder: boolean;
    isLoadingNewer: boolean;
    isLoadingLatest: boolean;
}

const PAGE_SIZE = 20;

export const useChatHistory = (
    chatId: UUID | undefined,
): UseChatHistoryResult => {
    const queryClient = useQueryClient();

    const [hasOlder, setHasOlder] = useState(true);
    const [hasNewer, setHasNewer] = useState(true);

    const [isLoadingCurrent, setIsLoadingCurrent] = useState(false);
    const [isLoadingOlder, setIsLoadingOlder] = useState(false);
    const [isLoadingNewer, setIsLoadingNewer] = useState(false);
    const [isLoadingLatest, setIsLoadingLatest] = useState(false);

    const [olderOffset, setOlderOffset] = useState<string | undefined>();
    const [newerOffset, setNewerOffset] = useState<string | undefined>();

    const loadHistory = useCallback(
        async (
            historyType: ChatHistoryType,
            offset?: string,
        ): Promise<MessageDto[]> => {
            if (!chatId) {
                return [];
            }

            return queryClient.fetchQuery({
                queryFn: () =>
                    messageApi.getChatHistory(chatId, historyType, offset),
                queryKey: messageKeysFactory.chatHistory(
                    chatId,
                    historyType,
                    offset,
                ),
            });
        },
        [chatId, queryClient],
    );

    const loadCurrent = useCallback(async (): Promise<MessageDto[]> => {
        if (!chatId) {
            return [];
        }

        setIsLoadingCurrent(true);

        try {
            const messages = await loadHistory('CURRENT');

            const firstMessage = messages.at(0);
            const lastMessage = messages.at(-1);

            const firstUnreadIndex = messages.findIndex(
                (message) => !message.seen,
            );

            const readMessagesCount =
                firstUnreadIndex === -1 ? messages.length : firstUnreadIndex;

            const unreadMessagesCount =
                firstUnreadIndex === -1
                    ? 0
                    : messages.length - firstUnreadIndex;

            setOlderOffset(firstMessage?.processedAt);
            setNewerOffset(lastMessage?.processedAt);

            setHasOlder(readMessagesCount === PAGE_SIZE);
            setHasNewer(unreadMessagesCount === PAGE_SIZE);

            return messages;
        } finally {
            setIsLoadingCurrent(false);
        }
    }, [chatId, loadHistory]);

    const loadOlder = useCallback(async (): Promise<MessageDto[]> => {
        if (!chatId || !hasOlder || isLoadingOlder) {
            return [];
        }

        setIsLoadingOlder(true);

        try {
            const messages = await loadHistory('OLDER', olderOffset);

            if (messages.length === 0) {
                setHasOlder(false);
                return [];
            }

            const firstMessage = messages.at(0);

            setOlderOffset(firstMessage?.processedAt);
            setHasOlder(messages.length === PAGE_SIZE);

            return messages;
        } finally {
            setIsLoadingOlder(false);
        }
    }, [chatId, hasOlder, isLoadingOlder, loadHistory, olderOffset]);

    const loadNewer = useCallback(async (): Promise<MessageDto[]> => {
        if (!chatId || !hasNewer || isLoadingNewer) {
            return [];
        }

        setIsLoadingNewer(true);

        try {
            const messages = await loadHistory('NEWER', newerOffset);

            if (messages.length === 0) {
                setHasNewer(false);
                return [];
            }

            const lastMessage = messages.at(-1);

            setNewerOffset(lastMessage?.processedAt);
            setHasNewer(messages.length === PAGE_SIZE);

            return messages;
        } finally {
            setIsLoadingNewer(false);
        }
    }, [chatId, hasNewer, isLoadingNewer, loadHistory, newerOffset]);

    const loadLatest = useCallback(async (): Promise<MessageDto[]> => {
        if (!chatId || !hasNewer || isLoadingLatest) {
            return [];
        }

        setIsLoadingLatest(true);

        try {
            return await loadHistory('NEWER', dayjs().toISOString());
        } finally {
            setIsLoadingLatest(false);
        }
    }, [chatId, hasNewer, isLoadingLatest, loadHistory]);

    useEffect(() => {
        setHasOlder(true);
        setHasNewer(true);
        setOlderOffset(undefined);
        setNewerOffset(undefined);
        queryClient.invalidateQueries({
            queryKey: messageKeysFactory.chatsHistory(),
        });
    }, [chatId, queryClient]);

    return {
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
    };
};
