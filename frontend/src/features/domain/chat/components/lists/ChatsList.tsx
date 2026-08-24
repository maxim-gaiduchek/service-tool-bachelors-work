import React, { useEffect, useMemo, useState } from 'react';

import { useQueryClient } from '@tanstack/react-query';
import { Typography } from 'antd';
import { UUID } from 'node:crypto';
import { useTranslation } from 'react-i18next';

import { ScrollableFlex, StretchedFlex } from 'components/containers';
import { LoadingLayout } from 'components/layout';

import { useUser } from 'features/auth';
import dayjs from 'features/dates';
import { useLanguageConfig } from 'features/lang';
import { useChatsSubscription } from 'features/websocket';

import {
    ChatDto,
    chatKeysFactory,
    ChatsSearchParams,
    isChatFiltered,
    useUserChatsQuery,
} from 'features/domain/chat';

import { ChatsListHeader } from './ChatsListHeader';
import { ChatsListItem } from './ChatsListItem';

interface ChatsListProps {
    activeChatId?: UUID;
    onChatSelect?: (chat: ChatDto | undefined) => void;
}

export const ChatsList: React.FC<ChatsListProps> = ({
    activeChatId,
    onChatSelect,
}) => {
    const { user } = useUser();
    const { id: userId } = user!;

    const { data: chats, isPending: loadingChats } = useUserChatsQuery(
        userId,
        0,
        true,
        true,
    );

    const [chatsState, setChatsState] = useState<ChatDto[]>([]);

    const queryClient = useQueryClient();

    const { lang } = useLanguageConfig();
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.list',
    });
    const { t: tCommon } = useTranslation();

    const [filterParams, setFilterParams] = useState<ChatsSearchParams>({
        closed: false,
    });

    useEffect(() => {
        queryClient.invalidateQueries({
            queryKey: chatKeysFactory.all(),
        });
    }, [queryClient]);

    useEffect(() => {
        setChatsState(chats ?? []);
    }, [chats]);

    useChatsSubscription({
        key: `chats-users-${userId}`,
        userId,
        onUpdate: (chat) => {
            setChatsState((current) => {
                const withoutUpdatedChat = current.filter(
                    (currentChat) => currentChat.id !== chat.id,
                );
                return [...withoutUpdatedChat, chat];
            });
        },
    });

    useEffect(() => {
        if (!activeChatId || loadingChats) {
            return;
        }
        const activeChat = chatsState.find((chat) => chat.id === activeChatId);
        if (activeChat) {
            onChatSelect?.(activeChat);
        }
    }, [activeChatId, chatsState, loadingChats, onChatSelect]);

    const chatsToShow = useMemo(
        () =>
            [...chatsState]
                .filter((chat) =>
                    isChatFiltered(chat, filterParams, user, lang, tCommon),
                )
                .sort((a, b) => {
                    if (a.lastMessage && !b.lastMessage) {
                        return -1;
                    }
                    if (!a.lastMessage && b.lastMessage) {
                        return 1;
                    }
                    if (a.lastMessage && b.lastMessage) {
                        const aTime = dayjs(a.lastMessage.processedAt).valueOf();
                        const bTime = dayjs(b.lastMessage.processedAt).valueOf();
                        return bTime - aTime;
                    }
                    const aCreatedAt = dayjs(a.createdAt).valueOf();
                    const bCreatedAt = dayjs(b.createdAt).valueOf();
                    return bCreatedAt - aCreatedAt;
                }),
        [chatsState, filterParams, lang, tCommon, user],
    );

    if (loadingChats) {
        return (
            <StretchedFlex byHeight byWidth>
                <LoadingLayout />
            </StretchedFlex>
        );
    }

    return (
        <ScrollableFlex
            vertical
            style={{
                width: '100%',
                height: '100%',
            }}
        >
            <ChatsListHeader
                filterParams={filterParams}
                setFilterParams={setFilterParams}
            />

            {chatsToShow.length > 0 &&
                chatsToShow.map((chat) => (
                    <ChatsListItem
                        key={`chat-list-item-${chat.id}`}
                        chat={chat}
                        onClick={() => onChatSelect?.(chat)}
                        active={chat.id === activeChatId}
                    />
                ))}

            {chatsToShow.length === 0 && (
                <StretchedFlex byHeight byWidth align="center" justify="center">
                    <Typography.Text strong ellipsis>
                        {t('noChats')}
                    </Typography.Text>
                </StretchedFlex>
            )}
        </ScrollableFlex>
    );
};
