import React, { PropsWithChildren, useCallback } from 'react';

import {
    CloseOutlined,
    CopyOutlined,
    DeleteOutlined,
    EditOutlined,
} from '@ant-design/icons';
import { Dropdown, DropdownProps, MenuProps, Typography } from 'antd';
import { useTranslation } from 'react-i18next';

import { useApp } from 'components/antd';
import { TextWithIcon } from 'components/text';

import { useUser } from 'features/auth';
import { UuidDto } from 'features/common';
import { useWebsocket } from 'features/websocket';

import {
    ChatMessage,
    isPersistedMessage,
    useEditedAtText,
} from 'features/domain/message';

import styles from './UserMessageMenu.module.scss';

interface UserMessageMenuProps extends DropdownProps, PropsWithChildren {
    message: ChatMessage;
    onEdit?: () => void;
    onDelete?: () => void;
    isMessageEditing?: boolean;
    isMessageLoading?: boolean;
}

export const UserMessageMenu: React.FC<UserMessageMenuProps> = ({
    message,
    children,
    onEdit,
    onDelete,
    isMessageEditing = false,
    isMessageLoading = false,
    ...dropdownProps
}) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.item',
    });
    const { notification } = useApp();
    const { publish } = useWebsocket();
    const { user } = useUser();

    const isCurrentUser = message.sender.user.id === user?.id;
    const editedAt = useEditedAtText(message);

    const handleCopy = useCallback(async () => {
        if (!message.content) {
            return;
        }
        try {
            await navigator.clipboard.writeText(message.content);
            notification.success({ title: t('menu.actions.copy.success') });
        } catch (error) {
            console.error('Failed to copy message', error);
            notification.error({ title: t('menu.actions.copy.error') });
        }
    }, [message.content, notification, t]);

    const handleEdit = useCallback(() => {
        if (
            !isCurrentUser ||
            !isPersistedMessage(message) ||
            !message.processed
        ) {
            return;
        }
        onEdit?.();
    }, [isCurrentUser, message, onEdit]);

    const handleDelete = useCallback(() => {
        if (
            !isCurrentUser ||
            !isPersistedMessage(message) ||
            !message.processed
        ) {
            return;
        }
        const deleteMessage: UuidDto = {
            id: message.id,
        };
        publish('/app/chats/message.delete', deleteMessage);
        onDelete?.();
    }, [isCurrentUser, message, onDelete, publish]);

    const handleMenuClick: MenuProps['onClick'] = useCallback(
        ({ key }: { key: string }) => {
            const handlers: Record<string, () => void | Promise<void>> = {
                copy: handleCopy,
                edit: handleEdit,
                'delete-confirm': handleDelete,
            };

            handlers[key]?.();
        },
        [handleCopy, handleEdit, handleDelete],
    );

    const menuProps: MenuProps = {
        onClick: handleMenuClick,
        expandIcon: null,
        triggerSubMenuAction: 'click',
        items: [
            {
                key: 'copy',
                label: t('menu.actions.copy.title'),
                icon: <CopyOutlined />,
                disabled: !message.content,
            },
            ...(isCurrentUser
                ? [
                      {
                          key: 'edit',
                          label: t('menu.actions.edit.title'),
                          icon: <EditOutlined />,
                      },
                      {
                          key: 'delete',
                          label: (
                              <Typography.Text className={styles.deleteMenu}>
                                  {t('menu.actions.delete.title')}
                              </Typography.Text>
                          ),
                          icon: (
                              <DeleteOutlined className={styles.deleteMenu} />
                          ),
                          children: [
                              {
                                  key: 'delete-confirm',
                                  label: t('menu.actions.delete.confirm'),
                                  danger: true,
                                  icon: <DeleteOutlined />,
                              },
                              {
                                  key: 'delete-cancel',
                                  label: t('menu.actions.delete.cancel'),
                                  icon: <CloseOutlined />,
                              },
                          ],
                      },
                  ]
                : []),
        ],
    };

    const popupRender: DropdownProps['popupRender'] = useCallback(
        (menu: React.ReactNode) => (
            <div className={styles.popup}>
                {editedAt && (
                    <TextWithIcon
                        className={styles.editedAt}
                        icon={<EditOutlined style={{ marginRight: 4 }} />}
                    >
                        {editedAt}
                    </TextWithIcon>
                )}
                {menu}
            </div>
        ),
        [editedAt],
    );

    if (isMessageEditing || isMessageLoading) {
        return children;
    }
    return (
        <Dropdown
            menu={menuProps}
            popupRender={popupRender}
            trigger={['contextMenu']}
            {...dropdownProps}
        >
            {children}
        </Dropdown>
    );
};
