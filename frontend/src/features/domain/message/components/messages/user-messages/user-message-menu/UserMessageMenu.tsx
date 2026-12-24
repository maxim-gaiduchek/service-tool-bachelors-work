import React, { useState } from 'react';

import {
    CopyOutlined,
    DeleteOutlined,
    EditOutlined,
    EllipsisOutlined,
} from '@ant-design/icons';
import { Button, Dropdown, DropdownProps, MenuProps } from 'antd';
import { useTranslation } from 'react-i18next';

import { useApp } from 'components/antd';
import { EntityBadge } from 'components/text';
import { joinClassNames } from 'utils/class-names';

import { ChatMessage, useEditedAtText } from 'features/domain/message';

import styles from './UserMessageMenu.module.scss';

interface UserMessageMenuProps {
    message: ChatMessage;
    editable: boolean;
    disabled?: boolean;
    onEdit: () => void;
    onDelete: () => void;
    children: (menuButton: React.ReactNode) => React.ReactNode;
}

export const UserMessageMenu: React.FC<UserMessageMenuProps> = ({
    message,
    editable,
    disabled = false,
    onEdit,
    onDelete,
    children,
}) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.item.menu',
    });
    const { notification, modal } = useApp();
    const editedAt = useEditedAtText(message);

    const [openTrigger, setOpenTrigger] = useState<'button' | 'context'>();

    const handleCopy = async () => {
        if (!message.content) {
            return;
        }
        try {
            await navigator.clipboard.writeText(message.content);
            notification.success({ title: t('actions.copy.success') });
        } catch {
            notification.error({ title: t('actions.copy.error') });
        }
    };

    const handleDelete = () =>
        modal.confirm({
            title: t('actions.delete.confirmTitle'),
            content: t('actions.delete.confirmDescription'),
            okText: t('actions.delete.confirm'),
            okButtonProps: { danger: true },
            cancelText: t('actions.delete.cancel'),
            onOk: onDelete,
        });

    const menu: MenuProps = {
        items: [
            {
                key: 'copy',
                label: t('actions.copy.title'),
                icon: <CopyOutlined />,
                disabled: !message.content,
                onClick: handleCopy,
            },
            ...(editable
                ? [
                      {
                          key: 'edit',
                          label: t('actions.edit.title'),
                          icon: <EditOutlined />,
                          onClick: onEdit,
                      },
                      {
                          key: 'delete',
                          label: t('actions.delete.title'),
                          icon: <DeleteOutlined />,
                          danger: true,
                          onClick: handleDelete,
                      },
                  ]
                : []),
        ],
    };

    const popupRender: DropdownProps['popupRender'] = (menuNode) => (
        <div className={styles.popup}>
            {editedAt && (
                <EntityBadge className={styles.editedAt} icon={<EditOutlined />}>
                    {editedAt}
                </EntityBadge>
            )}
            {menuNode}
        </div>
    );

    const handleOpenChange =
        (trigger: 'button' | 'context') => (open: boolean) =>
            setOpenTrigger(open ? trigger : undefined);

    const menuButton = disabled ? null : (
        <Dropdown
            menu={menu}
            popupRender={popupRender}
            trigger={['click']}
            placement="topRight"
            open={openTrigger === 'button'}
            onOpenChange={handleOpenChange('button')}
        >
            <Button
                type="text"
                size="small"
                icon={<EllipsisOutlined />}
                aria-label={t('more')}
                className={joinClassNames(
                    styles.button,
                    openTrigger === 'button' && styles.buttonOpen,
                )}
            />
        </Dropdown>
    );

    return (
        <Dropdown
            menu={menu}
            popupRender={popupRender}
            trigger={['contextMenu']}
            disabled={disabled}
            open={!disabled && openTrigger === 'context'}
            onOpenChange={handleOpenChange('context')}
        >
            {children(menuButton)}
        </Dropdown>
    );
};
