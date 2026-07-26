import React, { useEffect, useMemo, useState } from 'react';

import { useQueryClient } from '@tanstack/react-query';
import { Typography } from 'antd';
import dayjs from 'dayjs';
import { useUser } from "features/auth";
import {
    ChatDto,
    chatKeysFactory,
    fetchChatTitle,
    useUserChatsQuery,
} from 'features/domain/chat';
import { useLanguageConfig } from 'features/lang';
import { useChatsSubscription } from 'features/websocket';
import { useTranslation } from 'react-i18next';

import { ScrollableFlex, StretchedFlex } from 'components/containers';
import { LoadingLayout } from 'components/layout';
import { PageHeader } from 'components/text';

import { ChatsListItem } from './ChatsListItem';

interface ChatsListProps {
    activeChat?: ChatDto;
    onChatSelect?: (chat: ChatDto) => void;
}

export const ChatsList: React.FC<ChatsListProps> = ({
    activeChat,
    onChatSelect,
}) => {
    const { user } = useUser();
    const { id: userId } = user!;
    const { id: activeChatId } = activeChat ?? {};
    const { data: chats, isPending: loadingChats } = useUserChatsQuery(userId);
    const [chatsState, setChatsState] = useState<ChatDto[]>([]);

    const queryClient = useQueryClient();
    useEffect(() => {
        queryClient.invalidateQueries({
            queryKey: chatKeysFactory.all(),
        });
    }, [queryClient]);

    const { t } = useTranslation();
    const { lang } = useLanguageConfig();
    const ns = 'chat.page.root.list';

    useEffect(() => {
        setChatsState(chats ?? []);
    }, [chats]);

    useChatsSubscription({
        key: `chats-users-${userId}`,
        userId,
        onUpdate: (chat) => {
            setChatsState((prev) => {
                const prevWithoutUpdatedChat = prev.filter(
                    (prevChat) => prevChat.id !== chat.id,
                );
                return [...prevWithoutUpdatedChat, chat];
            });
        },
    });

    useEffect(() => {
        const activeChatState = chatsState.find(
            (chat) => chat.id === activeChatId,
        );
        if (activeChatState) {
            onChatSelect?.(activeChatState);
        }
    }, [chatsState, onChatSelect]);

    const sortedChats = useMemo(
        () =>
            [...chatsState].sort((a, b) => {
                if (a.lastMessage && !b.lastMessage) {
                    return -1;
                }
                if (!a.lastMessage && b.lastMessage) {
                    return 1;
                }
                if (a.lastMessage && b.lastMessage) {
                    const aTime = dayjs(a.lastMessage.createdAt).valueOf();
                    const bTime = dayjs(b.lastMessage.createdAt).valueOf();
                    return bTime - aTime;
                }
                const aCreatedAt = dayjs(a.createdAt).valueOf();
                const bCreatedAt = dayjs(b.createdAt).valueOf();
                return bCreatedAt - aCreatedAt;
            }),
        [chatsState],
    );

    const activeChatTitle = useMemo(() => {
        if (!activeChat) {
            return undefined;
        }
        return fetchChatTitle(activeChat, userId, lang, t);
    }, [activeChat, lang, t, userId]);

    if (loadingChats) {
        return (
            <StretchedFlex byHeight style={{ width: '30%' }}>
                <LoadingLayout />
            </StretchedFlex>
        );
    }
    if (!chats || chats.length === 0) {
        return (
            <StretchedFlex
                byHeight
                style={{ width: '30%' }}
                align="center"
                justify="center"
            >
                <Typography.Text strong ellipsis>
                    {t(`${ns}.noChats`)}
                </Typography.Text>
            </StretchedFlex>
        );
    }
    return (
        <StretchedFlex vertical byHeight style={{ width: '30%' }} gap="large">
            <PageHeader
                title={t('chat.page.root.title')}
                path
                extraPath={
                    activeChatTitle
                        ? [
                              {
                                  path: activeChatTitle,
                              },
                          ]
                        : undefined
                }
            />
            <ScrollableFlex
                vertical
                style={{
                    height: '100%',
                }}
            >
                {sortedChats?.map((chat) => (
                    <ChatsListItem
                        chat={chat}
                        onClick={() => onChatSelect?.(chat)}
                        active={chat.id === activeChatId}
                    />
                ))}
            </ScrollableFlex>
        </StretchedFlex>
    );
};
