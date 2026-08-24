import React from 'react';

import { Badge, Card, Col, Row, Space, theme, Typography } from 'antd';

import { CenteredLayout } from 'components/layout';

import dayjs from 'features/dates';

import { ChatAvatar, ChatDto, ChatTitle } from 'features/domain/chat';

import { ChatsListItemLastMessage } from './ChatsListItemLastMessage';

interface ChatsListItemProps {
    chat: ChatDto;
    onClick?: () => void;
    active?: boolean;
}

export const ChatsListItem: React.FC<ChatsListItemProps> = ({
    chat,
    onClick,
    active,
}) => {
    const { token } = theme.useToken();

    const { unread, lastMessage } = chat;

    const formatTime = (date?: string) => {
        if (!date) {
            return '';
        }
        const d = dayjs(date);
        if (d.isSame(dayjs(), 'day')) {
            return d.format('LT');
        }
        return d.format('L LT');
    };

    return (
        <Card
            hoverable
            onClick={onClick}
            style={{
                padding: 8,
                cursor: 'pointer',
                background: active ? token.colorPrimaryBg : undefined,
                border: active
                    ? `1px solid ${token.colorPrimary}`
                    : `1px solid ${token.colorBorder}`,
                transition: 'all 0.2s',
            }}
            styles={{
                body: {
                    padding: 0,
                },
            }}
        >
            <Row
                gutter={12}
                align="middle"
                wrap={false}
                style={{ padding: 12 }}
            >
                <Col flex="85px">
                    <CenteredLayout>
                        <ChatAvatar
                            chat={chat}
                            avatarGroupProps={{
                                max: { popover: { open: false } },
                            }}
                        />
                    </CenteredLayout>
                </Col>

                <Col
                    flex="auto"
                    style={{
                        minWidth: 0,
                        display: 'flex',
                        flexDirection: 'column',
                        justifyContent: 'space-between',
                    }}
                >
                    <ChatTitle chat={chat} />
                    <ChatsListItemLastMessage chat={chat} />
                </Col>

                <Col flex="none">
                    <Space
                        vertical
                        size={4}
                        align="end"
                        style={{ width: '100%' }}
                    >
                        <Typography.Text
                            type="secondary"
                            style={{
                                fontSize: 12,
                                whiteSpace: 'nowrap',
                            }}
                        >
                            {formatTime(lastMessage?.processedAt)}
                        </Typography.Text>

                        {unread ? (
                            <Badge count={unread} size="small" />
                        ) : (
                            <div style={{ height: 20 }} />
                        )}
                    </Space>
                </Col>
            </Row>
        </Card>
    );
};
