import React, { RefObject, useEffect, useMemo, useRef, useState } from 'react';

import { CheckOutlined, LoadingOutlined } from '@ant-design/icons';
import { Flex, Space, theme, Typography } from 'antd';
import { useUser } from 'features/auth';
import dayjs from 'features/dates';
import { MessageDto } from 'features/domain/message';
import { buildUserName, UserAvatar } from 'features/domain/user';
import { useLanguageConfig } from 'features/lang';
import { useMessagesSubscription, useWebsocket } from 'features/websocket';
import { useTranslation } from 'react-i18next';

import { useElementVisibleInContainer } from 'hooks';

interface MessageItemProps {
    message: MessageDto;
    rootRef?: RefObject<Element | null>;
}

export const MessageItem: React.FC<MessageItemProps> = ({
    message: initMessage,
    rootRef,
}) => {
    const { t } = useTranslation();
    const { lang } = useLanguageConfig();
    const ns = 'chat.page.root.message.container.item';

    const { token } = theme.useToken();
    const { publish } = useWebsocket();

    const { user } = useUser();
    const { id: userId } = user!;

    const [message, setMessage] = useState<MessageDto | null>(initMessage);
    const sentinelRef = useRef<HTMLDivElement | null>(null);

    useEffect(() => {
        setMessage(initMessage);
    }, [initMessage]);

    const isMine = message?.sender?.user.id === userId;

    const formatTime = (date?: string) =>
        date ? dayjs(date).format('LT') : '';

    const hasBeenSeenByCurrent = useMemo(() => {
        if (!message?.seenBy?.length) {
            return false;
        }

        return message.seenBy.includes(userId);
    }, [message?.seenBy, userId]);

    const hasBeenSeenByOthers = useMemo(() => {
        if (!message?.seenBy?.length) {
            return false;
        }

        return message.seenBy.some((seenByUserId) => seenByUserId !== userId);
    }, [message?.seenBy, userId]);

    const [seenByCurrentUser, setSeenByCurrentUser] =
        useState(hasBeenSeenByCurrent);

    useEffect(() => {
        setSeenByCurrentUser(hasBeenSeenByCurrent);
    }, [hasBeenSeenByCurrent]);

    const isVisible = useElementVisibleInContainer({
        targetRef: sentinelRef,
        rootRef,
        rootMargin: '120px 0px 0px 0px',
        threshold: 0,
        enabled: !!message && !isMine && !seenByCurrentUser,
    });

    useEffect(() => {
        if (
            !isVisible ||
            !message ||
            isMine ||
            seenByCurrentUser ||
            !message.id
        ) {
            return;
        }

        publish('/app/chats/message.seen', {
            id: message.id,
        });

        setSeenByCurrentUser(true);
        setMessage((prev) =>
            prev
                ? {
                      ...prev,
                      seenBy: prev.seenBy?.includes(userId)
                          ? prev.seenBy
                          : [...(prev.seenBy ?? []), userId],
                  }
                : prev,
        );
    }, [isVisible, isMine, message, publish, seenByCurrentUser, userId]);

    const messageStatusIcon = useMemo(() => {
        if (!message || !isMine) {
            return null;
        }

        if (!message.createdAt) {
            return (
                <LoadingOutlined
                    style={{
                        fontSize: 12,
                        color: 'rgba(255, 255, 255, 0.7)',
                    }}
                />
            );
        }

        if (hasBeenSeenByOthers) {
            return (
                <Space.Compact>
                    <CheckOutlined
                        style={{
                            fontSize: 12,
                            color: 'rgba(255, 255, 255, 0.85)',
                        }}
                    />
                    <CheckOutlined
                        style={{
                            fontSize: 12,
                            marginLeft: -8,
                            color: 'rgba(255, 255, 255, 0.85)',
                        }}
                    />
                </Space.Compact>
            );
        }

        return (
            <CheckOutlined
                style={{
                    fontSize: 12,
                    color: 'rgba(255, 255, 255, 0.7)',
                }}
            />
        );
    }, [message, isMine, hasBeenSeenByOthers]);

    const { chat, temporaryId, id: messageId } = message ?? {};

    useMessagesSubscription({
        key: `chats-${chat?.id}-users-${userId}-messages-${messageId ?? temporaryId}`,
        userId,
        onUpdate: (newMessage) => {
            if (newMessage.chat.id !== chat?.id) {
                return;
            }

            if (
                newMessage.temporaryId &&
                newMessage.actionType === 'SEND' &&
                newMessage.temporaryId === temporaryId
            ) {
                setMessage(newMessage);
                // setMessage(null); // figure out how to delete and create new message consequently
                return;
            }

            if (newMessage.id !== messageId) {
                return;
            }

            if (newMessage.actionType === 'EDIT') {
                setMessage((prev) =>
                    prev
                        ? {
                              ...prev,
                              content: newMessage.content,
                              editedAt: newMessage.editedAt,
                          }
                        : prev,
                );
                return;
            }

            if (newMessage.actionType === 'SEEN') {
                setMessage((prev) =>
                    prev
                        ? {
                              ...prev,
                              seenBy: newMessage.seenBy ?? prev.seenBy,
                          }
                        : prev,
                );
                return;
            }

            if (newMessage.actionType === 'DELETE') {
                setMessage(null);
            }
        },
    });

    if (!message) {
        return null;
    }

    const metaColor = isMine
        ? 'rgba(255,255,255,.72)'
        : token.colorTextDescription;

    const wrapperStyle: React.CSSProperties = {
        display: 'flex',
        justifyContent: isMine ? 'flex-end' : 'flex-start',
        marginBottom: 8,
        padding: '0 10px',
    };

    const bubbleStyle: React.CSSProperties = {
        minWidth: '10%',
        maxWidth: '70%',
        padding: '8px 12px',
        borderRadius: 12,
        background: isMine ? token.colorPrimary : token.colorBgBase,
        boxShadow: '0 1px 3px rgba(0, 0, 0, 0.08)',
    };

    const contentStyle: React.CSSProperties = {
        display: 'block',
        color: isMine ? '#fff' : token.colorText,
        wordBreak: 'break-word',
        whiteSpace: 'pre-wrap',
        marginTop: isMine ? 0 : 4,
    };

    const metaStyle: React.CSSProperties = {
        fontSize: 11,
        color: metaColor,
    };

    const { sender } = message;

    return (
        <div ref={sentinelRef} style={wrapperStyle}>
            <div style={bubbleStyle}>
                {!isMine && (
                    <Flex
                        align="center"
                        gap="small"
                        style={{ marginBottom: 4 }}
                    >
                        <UserAvatar avatars={sender.user.avatars} />
                        <Typography.Text strong>
                            {buildUserName(sender.user, lang)}
                        </Typography.Text>
                    </Flex>
                )}

                {message.content && (
                    <Typography.Text style={contentStyle}>
                        {message.content}
                    </Typography.Text>
                )}

                <Flex
                    justify="flex-end"
                    gap={6}
                    align="center"
                    style={{ marginTop: 4 }}
                >
                    {message.editedAt && (
                        <Typography.Text style={metaStyle}>
                            {t(`${ns}.edited`)}
                        </Typography.Text>
                    )}

                    {message.createdAt && (
                        <Typography.Text style={metaStyle}>
                            {formatTime(message.createdAt)}
                        </Typography.Text>
                    )}

                    {messageStatusIcon}
                </Flex>
            </div>
        </div>
    );
};

