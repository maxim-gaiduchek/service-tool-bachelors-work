import React, { useRef, useState } from 'react';

import { CheckOutlined, LoadingOutlined } from '@ant-design/icons';
import { Tooltip } from 'antd';
import { useTranslation } from 'react-i18next';

import { useElementVisibleInContainer } from 'hooks';
import { joinClassNames } from 'utils/class-names';

import { useUser } from 'features/auth';
import dayjs from 'features/dates';

import {
    ChatMessage,
    ChatMessageActions,
    isPersistedMessage,
    useEditedAtText,
} from 'features/domain/message';
import { UserBadge } from 'features/domain/user';

import { UserMessageContent } from './user-message-content';
import { UserMessageMenu } from './user-message-menu';

import styles from './UserMessage.module.scss';

const IMAGES_PRELOAD_MARGIN = '300px 0px';

interface UserMessageProps {
    message: ChatMessage;
    readOnly?: boolean;
    actions: ChatMessageActions;
}

export const UserMessage: React.FC<UserMessageProps> = ({
    message,
    readOnly = false,
    actions,
}) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.item',
    });
    const { user } = useUser();

    const [isNearViewport, setIsNearViewport] = useState(false);
    const [isEditing, setIsEditing] = useState(false);
    const [isDeleting, setIsDeleting] = useState(false);

    const wrapperRef = useRef<HTMLDivElement | null>(null);

    const isOwn = message.sender.user.id === user?.id;
    const isPersisted = isPersistedMessage(message);
    const isActionable = isPersisted && message.processed && !isDeleting;
    const isSeenByCurrent =
        isOwn ||
        (isPersisted &&
            (!!message.seen || !!message.seenBy?.includes(user?.id ?? -1)));

    if (readOnly && isEditing) {
        setIsEditing(false);
    }

    useElementVisibleInContainer({
        targetRef: wrapperRef,
        rootMargin: IMAGES_PRELOAD_MARGIN,
        enabled: !isNearViewport,
        onVisible: () => setIsNearViewport(true),
    });

    useElementVisibleInContainer({
        targetRef: wrapperRef,
        enabled: !isSeenByCurrent && isPersisted && message.processed,
        onVisible: () => actions.markSeen(message),
    });

    const editedAt = useEditedAtText(message);

    const handleEditSave = (content: string) => {
        setIsEditing(false);
        if (!isPersisted) {
            return;
        }
        const trimmedContent = content.trim();
        if (
            (!trimmedContent && !message.documents?.length) ||
            trimmedContent === (message.content ?? '').trim()
        ) {
            return;
        }
        actions.editMessage(message, trimmedContent || undefined);
    };

    const handleDelete = () => {
        if (isPersisted && actions.deleteMessage(message)) {
            setIsDeleting(true);
        }
    };

    const isSeenByOthers =
        isPersisted &&
        !!message.seenBy?.some((seenByUserId) => seenByUserId !== user?.id);

    let statusIcon: React.ReactNode;
    if (!isOwn) {
        statusIcon = null;
    } else if (!message.processed || isDeleting) {
        statusIcon = <LoadingOutlined className={styles.statusIcon} />;
    } else {
        statusIcon = (
            <span
                className={joinClassNames(
                    styles.statusIcon,
                    isSeenByOthers && styles.statusIconSeen,
                )}
            >
                <CheckOutlined />
                {isSeenByOthers && <CheckOutlined />}
            </span>
        );
    }

    const metaClassName = joinClassNames(styles.meta, isOwn && styles.metaOwn);

    return (
        <div
            ref={wrapperRef}
            data-message-id={isPersisted ? message.id : undefined}
            className={joinClassNames(
                styles.wrapper,
                isOwn && styles.wrapperOwn,
            )}
        >
            <UserMessageMenu
                message={message}
                editable={isOwn && isActionable && !readOnly}
                disabled={isEditing}
                onEdit={() => setIsEditing(true)}
                onDelete={handleDelete}
            >
                {(menuButton) => (
                    <div
                        className={joinClassNames(
                            styles.bubble,
                            isOwn && styles.bubbleOwn,
                            isEditing && styles.bubbleEditing,
                        )}
                    >
                        {!isOwn && (
                            <div className={styles.sender}>
                                <UserBadge user={message.sender.user} strong />
                            </div>
                        )}

                        <UserMessageContent
                            message={message}
                            isOwn={isOwn}
                            isVisible={isNearViewport}
                            onRefreshDocuments={actions.refreshDocuments}
                            isEditing={isEditing}
                            onEditSave={handleEditSave}
                            onEditCancel={() => setIsEditing(false)}
                        />

                        <div className={styles.metaContainer}>
                            {menuButton}
                            {editedAt && (
                                <Tooltip title={editedAt} mouseEnterDelay={0.7}>
                                    <span className={metaClassName}>
                                        {t('edited')}
                                    </span>
                                </Tooltip>
                            )}
                            <span className={metaClassName}>
                                {dayjs(message.processedAt).format('LT')}
                            </span>
                            {statusIcon}
                        </div>
                    </div>
                )}
            </UserMessageMenu>
        </div>
    );
};
