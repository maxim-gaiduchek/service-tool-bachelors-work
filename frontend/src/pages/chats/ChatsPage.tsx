import React, { useEffect, useMemo, useRef } from 'react';

import { PATHS } from 'app/router';
import { useTranslation } from 'react-i18next';
import {
    Navigate,
    useLocation,
    useNavigate,
    useParams,
} from 'react-router-dom';

import { useApp } from 'components/antd';
import { LoadingFloat, useScreenBreakpoints } from 'components/layout';
import { DocumentTitle } from 'components/meta';

import { useUser } from 'features/auth';
import type { UUID } from 'features/common';
import { useWebsocket } from 'features/websocket';

import {
    ChatContainer,
    ChatsList,
    ChatType,
    useChatCreationModal,
    useChatTitle,
    useUserChatsQuery,
} from 'features/domain/chat';
import { WORKER_ROLES } from 'features/domain/user';

import { ChatsPageHeader } from './headers';

import styles from './ChatsPage.module.scss';

interface ChatsLocationState {
    openedFromChats?: boolean;
}

export const ChatsPage: React.FC = () => {
    const { chatId } = useParams<{ chatId: UUID }>();
    const navigate = useNavigate();
    const location = useLocation();
    const rebuiltHistoryKey = useRef<string>(undefined);

    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root',
    });
    const { notification } = useApp();
    const { isMobile } = useScreenBreakpoints();
    const { isConnecting, isError } = useWebsocket();
    const { user } = useUser();

    const allowedChatTypes = useMemo<ChatType[]>(
        () =>
            user?.roles.some((role) => WORKER_ROLES.includes(role))
                ? ['PERSONAL', 'GROUP', 'SERVICE_REQUEST']
                : ['SERVICE_REQUEST'],
        [user?.roles],
    );
    const creationModal = useChatCreationModal({
        allowedTypes: allowedChatTypes,
    });

    const { data: chats, isPending, isFetching } = useUserChatsQuery();
    const activeChat = chats?.find(({ id }) => id === chatId);
    const activeChatTitle = useChatTitle(activeChat);

    const openedFromChats =
        (location.state as ChatsLocationState | null)?.openedFromChats === true;

    useEffect(() => {
        if (
            !chatId ||
            openedFromChats ||
            rebuiltHistoryKey.current === location.key
        ) {
            return;
        }
        rebuiltHistoryKey.current = location.key;
        navigate(PATHS.COMMUNICATIONS.CHATS.ROOT, { replace: true });
        navigate(PATHS.COMMUNICATIONS.CHATS.DETAIL(chatId), {
            state: { openedFromChats: true },
        });
    }, [chatId, location.key, navigate, openedFromChats]);

    useEffect(() => {
        if (isError) {
            notification.error({
                key: 'chats-connection-failed',
                title: t('errors.connectionFailed'),
            });
        }
    }, [isError, notification, t]);

    if (chatId && chats && !activeChat && !isFetching) {
        return <Navigate to={PATHS.COMMUNICATIONS.CHATS.ROOT} replace />;
    }

    const showList = !isMobile || !chatId;
    const showChat = !isMobile || !!chatId;

    return (
        <>
            <DocumentTitle
                path={[
                    ...(activeChatTitle ? [activeChatTitle] : []),
                    t('title'),
                ]}
            />
            <div className={styles.page}>
                {isMobile && (
                    <ChatsPageHeader activeChatTitle={activeChatTitle} />
                )}
                {creationModal.modal}
                <div className={styles.layout}>
                    {showList && (
                        <div className={styles.list}>
                            {!isMobile && (
                                <ChatsPageHeader
                                    activeChatTitle={activeChatTitle}
                                />
                            )}
                            <div className={styles.listBody}>
                                <ChatsList
                                    chats={chats}
                                    loading={isPending}
                                    activeChatId={chatId}
                                    onCreate={creationModal.show}
                                />
                                <LoadingFloat visible={isConnecting} />
                            </div>
                        </div>
                    )}
                    {showChat && (
                        <ChatContainer
                            chat={activeChat}
                            loading={!!chatId && isPending}
                        />
                    )}
                </div>
            </div>
        </>
    );
};
