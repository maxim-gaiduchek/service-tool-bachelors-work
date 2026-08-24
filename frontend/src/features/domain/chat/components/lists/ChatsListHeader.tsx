import React, { useEffect, useState } from 'react';

import {
    CheckCircleOutlined,
    MessageOutlined,
    TeamOutlined,
    ToolOutlined,
    UserOutlined,
} from '@ant-design/icons';
import { GetProps, Input, Tabs, TabsProps } from 'antd';
import { useTranslation } from 'react-i18next';

import { StretchedFlex } from 'components/containers';

import { ChatsSearchParams, ChatType } from 'features/domain/chat';
import { ChatsListHeaderTabLabel } from 'features/domain/chat/components/lists/ChatsListHeaderTabLabel';

type SearchProps = GetProps<typeof Input.Search>;

type ChatTabKey =
    | 'all-chats'
    | 'private-chats'
    | 'group-chats'
    | 'service-request-chats'
    | 'closed-chats';

const typeToTab: Partial<Record<ChatType, ChatTabKey>> = {
    PRIVATE: 'private-chats',
    GROUP: 'group-chats',
    SERVICE_REQUEST: 'service-request-chats',
};

const getActiveTab = (filterParams?: ChatsSearchParams): ChatTabKey => {
    if (filterParams?.closed) {
        return 'closed-chats';
    }

    if (filterParams?.types?.length === 1) {
        return typeToTab[filterParams.types[0]] ?? 'all-chats';
    }

    return 'all-chats';
};

interface ChatsListHeaderProps {
    filterParams?: ChatsSearchParams;
    setFilterParams?: React.Dispatch<React.SetStateAction<ChatsSearchParams>>;
}

export const ChatsListHeader: React.FC<ChatsListHeaderProps> = ({
    filterParams,
    setFilterParams,
}) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.list.header',
    });

    const [activeKey, setActiveKey] = useState<ChatTabKey>(
        getActiveTab(filterParams),
    );

    useEffect(() => {
        setActiveKey(getActiveTab(filterParams));
    }, [filterParams]);

    const handleOnSearch: SearchProps['onSearch'] = (value) => {
        setFilterParams?.((prev) => ({
            ...prev,
            title: value || undefined,
        }));
    };

    const handleTabChange = (key: string) => {
        setActiveKey((key as ChatTabKey | undefined) ?? 'all-chats');
        setFilterParams?.((prev) => {
            if (key === 'all-chats') {
                return {
                    ...prev,
                    types: undefined,
                    closed: false,
                };
            }
            if (key === 'private-chats') {
                return {
                    ...prev,
                    types: ['PRIVATE'],
                    closed: false,
                };
            }
            if (key === 'group-chats') {
                return {
                    ...prev,
                    types: ['GROUP'],
                    closed: false,
                };
            }
            if (key === 'service-request-chats') {
                return {
                    ...prev,
                    types: ['SERVICE_REQUEST'],
                    closed: false,
                };
            }
            if (key === 'closed-chats') {
                return {
                    ...prev,
                    types: undefined,
                    closed: true,
                };
            }
            return prev;
        });
    };

    const tabItems: TabsProps['items'] = [
        {
            key: 'all-chats',
            icon: <MessageOutlined />,
            label: (
                <ChatsListHeaderTabLabel
                    key="allChatsTab"
                    filterParams={{
                        closed: false,
                    }}
                >
                    {t('tabs.allChats.label')}
                </ChatsListHeaderTabLabel>
            ),
        },
        {
            key: 'service-request-chats',
            icon: <ToolOutlined />,
            label: (
                <ChatsListHeaderTabLabel
                    key="serviceRequestChatsTab"
                    filterParams={{
                        types: ['SERVICE_REQUEST'],
                        closed: false,
                    }}
                >
                    {t('tabs.serviceRequestChats.label')}
                </ChatsListHeaderTabLabel>
            ),
        },
        {
            key: 'group-chats',
            icon: <TeamOutlined />,
            label: (
                <ChatsListHeaderTabLabel
                    key="groupChatsTab"
                    filterParams={{
                        types: ['GROUP'],
                        closed: false,
                    }}
                >
                    {t('tabs.groupChats.label')}
                </ChatsListHeaderTabLabel>
            ),
        },
        {
            key: 'private-chats',
            icon: <UserOutlined />,
            label: (
                <ChatsListHeaderTabLabel
                    key="privateChatsTab"
                    filterParams={{
                        types: ['PRIVATE'],
                        closed: false,
                    }}
                >
                    {t('tabs.privateChats.label')}
                </ChatsListHeaderTabLabel>
            ),
        },
        {
            key: 'closed-chats',
            icon: <CheckCircleOutlined />,
            label: (
                <ChatsListHeaderTabLabel
                    key="closedChatsTab"
                    filterParams={{
                        closed: true,
                    }}
                >
                    {t('tabs.closedChats.label')}
                </ChatsListHeaderTabLabel>
            ),
        },
    ];

    return (
        <StretchedFlex byWidth vertical>
            <Input.Search
                placeholder={t('search.placeholder')}
                defaultValue={filterParams?.title}
                onSearch={handleOnSearch}
                onChange={(e) => {
                    handleOnSearch(e.target.value);
                }}
                allowClear
            />
            <Tabs
                items={tabItems}
                activeKey={activeKey}
                onChange={handleTabChange}
            />
        </StretchedFlex>
    );
};
