import {
    forwardRef,
    RefObject,
    useCallback,
    useEffect,
    useMemo,
    useRef,
    useState,
} from 'react';

import { CheckOutlined, LoadingOutlined } from '@ant-design/icons';
import { Flex, Space, Tooltip, Typography } from 'antd';
import { useTranslation } from 'react-i18next';

import { useElementVisibleInContainer } from 'hooks';

import { useUser } from 'features/auth';
import dayjs from 'features/dates';
import { useLanguageConfig } from 'features/lang';
import { useMessagesSubscription, useWebsocket } from 'features/websocket';

import {
    ChatMessage,
    EditMessageDto,
    isPersistedMessage,
    MessageDto,
    useEditedAtText,
} from 'features/domain/message';
import { buildUserName, UserAvatar } from 'features/domain/user';

import { UserMessageContent } from './user-message-content';
import { UserMessageMenu } from './user-message-menu';

import styles from './UserMessage.module.scss';

interface UserMessageProps {
    message: ChatMessage;
    rootRef?: RefObject<Element | null>;
}

export const UserMessage = forwardRef<HTMLDivElement, UserMessageProps>(
    ({ message: initialMessage, rootRef }, ref) => {
        const { t } = useTranslation('chats', {
            keyPrefix: 'page.root.message.item',
        });

        const { lang } = useLanguageConfig();
        const { publish } = useWebsocket();

        const { user } = useUser();
        const { id: userId } = user!;

        const [message, setMessage] = useState<ChatMessage | undefined>(
            initialMessage,
        );

        const [shouldLoadImages, setShouldLoadImages] = useState(false);
        const [isMessageEditing, setIsMessageEditing] = useState(false);
        const [isMessageLoading, setIsMessageLoading] = useState(
            !initialMessage.processed,
        );

        const sentinelRef = useRef<HTMLDivElement | null>(null);

        const setRefs = useCallback(
            (node: HTMLDivElement | null) => {
                sentinelRef.current = node;

                if (typeof ref === 'function') {
                    ref(node);
                } else if (ref) {
                    ref.current = node;
                }
            },
            [ref],
        );

        const isMessageOfCurrentUser = message?.sender.user.id === userId;

        const hasBeenSeenByCurrent = useMemo(
            () => message?.seenBy?.includes(userId) ?? false,
            [message?.seenBy, userId],
        );

        const hasBeenSeenByOthers = useMemo(
            () =>
                message?.seenBy?.some(
                    (seenByUserId) => seenByUserId !== userId,
                ) ?? false,
            [message?.seenBy, userId],
        );

        const [seenByCurrentUser, setSeenByCurrentUser] =
            useState(hasBeenSeenByCurrent);

        useEffect(() => {
            setSeenByCurrentUser(hasBeenSeenByCurrent);
        }, [hasBeenSeenByCurrent]);

        const handleOnVisible = useCallback(() => {
            setShouldLoadImages(true);

            if (
                !message ||
                isMessageOfCurrentUser ||
                seenByCurrentUser ||
                !isPersistedMessage(message) ||
                !message.processed
            ) {
                return;
            }

            publish('/app/chats/message.seen', {
                id: message.id,
            });

            setSeenByCurrentUser(true);

            setMessage((prev) => {
                if (!prev) {
                    return prev;
                }
                return {
                    ...prev,
                    seenBy: prev.seenBy?.includes(userId)
                        ? prev.seenBy
                        : [...(prev.seenBy ?? []), userId],
                };
            });
        }, [
            isMessageOfCurrentUser,
            message,
            publish,
            seenByCurrentUser,
            userId,
        ]);

        useElementVisibleInContainer({
            targetRef: sentinelRef,
            rootRef,
            rootMargin: '300px 0px',
            threshold: 0,
            enabled: true,
            onVisible: handleOnVisible,
        });

        const messageStatusIcon = useMemo(() => {
            if (!isMessageOfCurrentUser || !message) {
                return null;
            }

            if (!message.processed || isMessageLoading) {
                return (
                    <LoadingOutlined style={{ fontSize: 12, color: 'white' }} />
                );
            }

            if (hasBeenSeenByOthers) {
                return (
                    <Space.Compact>
                        <CheckOutlined
                            style={{ fontSize: 12, color: 'white' }}
                        />
                        <CheckOutlined
                            style={{
                                fontSize: 12,
                                marginLeft: -8,
                                color: 'white',
                            }}
                        />
                    </Space.Compact>
                );
            }

            return <CheckOutlined style={{ fontSize: 12, color: 'white' }} />;
        }, [
            hasBeenSeenByOthers,
            isMessageOfCurrentUser,
            message,
            isMessageLoading,
        ]);

        const messageId =
            message && isPersistedMessage(message) ? message.id : undefined;

        const chatId = message?.chat.id;
        const temporaryId = message?.temporaryId;

        useMessagesSubscription({
            key: `chats-${chatId}-users-${userId}-messages-${messageId ?? temporaryId}`,
            userId,
            onUpdate: (newMessage) => {
                if (newMessage.chat.id !== message?.chat.id) {
                    return;
                }

                if (
                    newMessage.temporaryId &&
                    newMessage.actionType === 'SEND' &&
                    newMessage.temporaryId === temporaryId
                ) {
                    setMessage(
                        (prev) =>
                            ({
                                ...newMessage,
                                temporaryId: undefined,
                                documents:
                                    prev?.type === 'IMAGE'
                                        ? prev.documents
                                        : newMessage.documents,
                            }) as MessageDto,
                    );
                    setIsMessageLoading(!newMessage.processed);
                    return;
                }

                if (!messageId || newMessage.id !== messageId) {
                    return;
                }

                if (newMessage.actionType === 'EDIT') {
                    setMessage((prev) =>
                        prev
                            ? ({
                                  ...prev,
                                  content: newMessage.content,
                                  editedAt: newMessage.editedAt,
                              } as MessageDto)
                            : prev,
                    );

                    setIsMessageLoading(false);
                    return;
                }

                if (newMessage.actionType === 'SEEN') {
                    setMessage((prev) =>
                        prev
                            ? ({
                                  ...prev,
                                  seenBy: newMessage.seenBy ?? prev.seenBy,
                              } as MessageDto)
                            : prev,
                    );
                    return;
                }

                if (newMessage.actionType === 'DELETE') {
                    setMessage(undefined);
                    setIsMessageLoading(false);
                }
            },
        });

        const handleEditSave = useCallback(
            (content: string) => {
                if (
                    !message ||
                    !isMessageOfCurrentUser ||
                    !isPersistedMessage(message) ||
                    !message.processed
                ) {
                    return;
                }

                const trimmedContent = content.trim();
                const hasDocuments = Boolean(message.documents?.length);

                setIsMessageEditing(false);

                if (!trimmedContent && !hasDocuments) {
                    return;
                }

                if (trimmedContent === (message.content ?? '').trim()) {
                    return;
                }

                setIsMessageLoading(true);

                setMessage((prev) =>
                    prev
                        ? ({
                              ...prev,
                              content: trimmedContent || undefined,
                              editedAt: dayjs().toISOString(),
                          } as MessageDto)
                        : prev,
                );

                const editMessage: EditMessageDto = {
                    id: message.id,
                    content: trimmedContent || undefined,
                };

                publish('/app/chats/message.edit', editMessage);
            },
            [isMessageOfCurrentUser, message, publish],
        );

        const editedAt = useEditedAtText(message);

        if (!message) {
            return null;
        }

        const { sender } = message;

        return (
            <div
                ref={setRefs}
                data-message-id={messageId}
                className={`${styles.wrapper} ${
                    isMessageOfCurrentUser
                        ? styles.wrapperCurrent
                        : styles.wrapperOther
                }`}
            >
                <UserMessageMenu
                    message={message}
                    onEdit={() => setIsMessageEditing(true)}
                    onDelete={() => setIsMessageLoading(true)}
                    isMessageEditing={isMessageEditing}
                    isMessageLoading={isMessageLoading}
                >
                    <div
                        className={`${styles.bubble} ${
                            isMessageOfCurrentUser ? styles.bubbleCurrent : ''
                        }`}
                    >
                        {!isMessageOfCurrentUser && (
                            <Flex
                                align="center"
                                gap="small"
                                className={styles.sender}
                            >
                                <UserAvatar avatars={sender.user.avatars} />

                                <Typography.Text strong>
                                    {buildUserName(sender.user, lang)}
                                </Typography.Text>
                            </Flex>
                        )}

                        <UserMessageContent
                            message={message}
                            isCurrentUser={isMessageOfCurrentUser}
                            isVisible={shouldLoadImages}
                            isEditing={isMessageEditing}
                            onEditSave={handleEditSave}
                            onEditCancel={() => setIsMessageEditing(false)}
                        />

                        <Flex
                            justify="flex-end"
                            gap={6}
                            align="center"
                            className={styles.metaContainer}
                        >
                            {editedAt && (
                                <Tooltip title={editedAt} mouseEnterDelay={0.7}>
                                    <Typography.Text
                                        className={`${styles.meta} ${
                                            isMessageOfCurrentUser
                                                ? styles.metaCurrent
                                                : ''
                                        }`}
                                    >
                                        {t('edited')}
                                    </Typography.Text>
                                </Tooltip>
                            )}

                            <Typography.Text
                                className={`${styles.meta} ${
                                    isMessageOfCurrentUser
                                        ? styles.metaCurrent
                                        : ''
                                }`}
                            >
                                {dayjs(message.processedAt).format('LT')}
                            </Typography.Text>

                            {messageStatusIcon}
                        </Flex>
                    </div>
                </UserMessageMenu>
            </div>
        );
    },
);
