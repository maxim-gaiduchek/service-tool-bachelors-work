import React from 'react';

import {
    CheckCircleOutlined,
    MenuOutlined,
    MessageOutlined,
    PlusOutlined,
    SearchOutlined,
    TeamOutlined,
    ToolOutlined,
    UserOutlined,
} from '@ant-design/icons';
import { Button, Dropdown, Input, Tabs, TabsProps } from 'antd';
import { useTranslation } from 'react-i18next';

import {
    ChatsFilter,
    ChatsTab,
    isChatInTab,
    UnreadMessagesCountBadge,
} from 'features/domain/chat';

import styles from './ChatsList.module.scss';

const TAB_ICONS: Record<ChatsTab, React.ReactNode> = {
    ALL: <MessageOutlined />,
    SERVICE_REQUEST: <ToolOutlined />,
    GROUP: <TeamOutlined />,
    PERSONAL: <UserOutlined />,
    CLOSED: <CheckCircleOutlined />,
};

interface ChatsListHeaderProps {
    tabs: ChatsTab[];
    filter: ChatsFilter;
    onFilterChange: (filter: ChatsFilter) => void;
    onCreate?: () => void;
}

export const ChatsListHeader: React.FC<ChatsListHeaderProps> = ({
    tabs,
    filter,
    onFilterChange,
    onCreate,
}) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.list.header',
    });

    const tabItems: TabsProps['items'] = tabs.map((tab) => ({
        key: tab,
        icon: TAB_ICONS[tab],
        label: (
            <span className={styles.tabLabel}>
                {t(`tabs.${tab}`)}
                <UnreadMessagesCountBadge
                    predicate={(chat) => isChatInTab(chat, tab)}
                />
            </span>
        ),
    }));

    return (
        <div className={styles.header}>
            <div className={styles.search}>
                <Input
                    placeholder={t('search.placeholder')}
                    prefix={<SearchOutlined />}
                    value={filter.title}
                    onChange={(event) =>
                        onFilterChange({
                            ...filter,
                            title: event.target.value,
                        })
                    }
                    allowClear
                />
                {onCreate && (
                    <Dropdown
                        trigger={['click']}
                        placement="bottomRight"
                        menu={{
                            items: [
                                {
                                    key: 'create',
                                    icon: <PlusOutlined />,
                                    label: t('create'),
                                    onClick: onCreate,
                                },
                            ],
                        }}
                    >
                        <Button
                            icon={<MenuOutlined />}
                            aria-label={t('actions')}
                        />
                    </Dropdown>
                )}
            </div>
            <Tabs
                items={tabItems}
                activeKey={filter.tab}
                onChange={(tab) =>
                    onFilterChange({ ...filter, tab: tab as ChatsTab })
                }
                className={styles.tabs}
            />
        </div>
    );
};
