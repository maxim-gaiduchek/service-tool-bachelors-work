import React from 'react';

import { useTranslation } from 'react-i18next';

import { LoadingLayout } from 'components/layout';
import { joinClassNames } from 'utils/class-names';

import { useAppConfig } from 'features/app';

import {
    ChatAvatar,
    ChatDto,
    ChatInfoButton,
    ChatTitle,
} from 'features/domain/chat';
import { SystemMessage } from 'features/domain/message';

import { ChatConversation } from './ChatConversation';

import styles from './ChatContainer.module.scss';

interface ChatContainerProps {
    chat: ChatDto | undefined;
    loading?: boolean;
}

export const ChatContainer: React.FC<ChatContainerProps> = ({
    chat,
    loading = false,
}) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.container',
    });
    const { appTheme } = useAppConfig();

    return (
        <section
            className={joinClassNames(
                styles.container,
                appTheme === 'dark' ? styles.dark : styles.light,
            )}
        >
            {chat ? (
                <>
                    <header className={styles.title}>
                        <ChatAvatar chat={chat} />
                        <div className={styles.titleText}>
                            <ChatTitle chat={chat} fullInfo />
                        </div>
                        <ChatInfoButton chat={chat} />
                    </header>
                    <ChatConversation key={chat.id} chat={chat} />
                </>
            ) : (
                <div className={styles.placeholder}>
                    {loading ? (
                        <LoadingLayout />
                    ) : (
                        <SystemMessage>{t('chooseChat')}</SystemMessage>
                    )}
                </div>
            )}
        </section>
    );
};
