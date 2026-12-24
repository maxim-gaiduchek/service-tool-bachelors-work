import React, { useMemo, useState } from 'react';

import { Empty } from 'antd';
import { useTranslation } from 'react-i18next';

import { LoadingLayout } from 'components/layout';

import { useUser } from 'features/auth';
import type { UUID } from 'features/common';
import { useLanguageConfig } from 'features/lang';

import {
    ChatDto,
    ChatsFilter,
    getChatsTabs,
    getChatTitle,
    matchesChatsFilter,
    sortChatsByActivity,
} from 'features/domain/chat';

import { ChatsListHeader } from './ChatsListHeader';
import { ChatsListItem } from './ChatsListItem';

import styles from './ChatsList.module.scss';

interface ChatsListProps {
    chats: ChatDto[] | undefined;
    loading: boolean;
    activeChatId?: UUID;
    onCreate?: () => void;
}

export const ChatsList: React.FC<ChatsListProps> = ({
    chats,
    loading,
    activeChatId,
    onCreate,
}) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.list',
    });
    const { t: tRoot } = useTranslation();
    const { user } = useUser();
    const { lang } = useLanguageConfig();

    const [filter, setFilter] = useState<ChatsFilter>({ tab: 'ALL' });

    const tabs = useMemo(() => getChatsTabs(chats), [chats]);
    const activeFilter = useMemo<ChatsFilter>(
        () => (tabs.includes(filter.tab) ? filter : { ...filter, tab: 'ALL' }),
        [filter, tabs],
    );

    const chatsToShow = useMemo(
        () =>
            sortChatsByActivity(
                (chats ?? []).filter((chat) =>
                    matchesChatsFilter(
                        chat,
                        activeFilter,
                        getChatTitle(chat, user, lang, tRoot),
                    ),
                ),
            ),
        [activeFilter, chats, lang, tRoot, user],
    );

    return (
        <div className={styles.list}>
            <ChatsListHeader
                tabs={tabs}
                filter={activeFilter}
                onFilterChange={setFilter}
                onCreate={onCreate}
            />
            <div className={styles.items}>
                {loading && <LoadingLayout />}
                {!loading &&
                    chatsToShow.map((chat) => (
                        <ChatsListItem
                            key={chat.id}
                            chat={chat}
                            active={chat.id === activeChatId}
                            replace={!!activeChatId}
                        />
                    ))}
                {!loading && chatsToShow.length === 0 && (
                    <Empty
                        image={Empty.PRESENTED_IMAGE_SIMPLE}
                        description={t('noChats')}
                        className={styles.empty}
                    />
                )}
            </div>
        </div>
    );
};
