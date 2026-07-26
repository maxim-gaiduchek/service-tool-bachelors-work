import React from 'react';

import { theme, Typography } from 'antd';
import dayjs from 'features/dates';
import { useTranslation } from 'react-i18next';

interface ChatDateSeparatorProps {
    date: string;
}

export const ChatDateSeparator: React.FC<ChatDateSeparatorProps> = ({
    date,
}) => {
    const { t } = useTranslation();
    const ns = 'chat.page.root.message.container';

    const { token } = theme.useToken();

    const formatChatDate = (value: string): string => {
        const dateValue = dayjs(value);
        const today = dayjs();
        const yesterday = today.subtract(1, 'day');

        if (dateValue.isSame(today, 'day')) {
            return t(`${ns}.today`);
        }

        if (dateValue.isSame(yesterday, 'day')) {
            return t(`${ns}.yesterday`);
        }

        return dateValue.isSame(today, 'year')
            ? dateValue.format('D MMMM')
            : dateValue.format('D MMMM YYYY');
    };

    return (
        <div
            style={{
                position: 'sticky',
                top: 0,
                zIndex: 5,
                display: 'flex',
                justifyContent: 'center',
                padding: '8px 0',
                width: '100%',
                pointerEvents: 'none',
            }}
        >
            <Typography.Text
                strong
                style={{
                    background: token.colorBgBase,
                    border: `1px solid ${token.colorBorder}`,
                    boxShadow: token.boxShadowSecondary,
                    borderRadius: 999,
                    padding: '6px 12px',
                    pointerEvents: 'auto',
                }}
            >
                {formatChatDate(date)}
            </Typography.Text>
        </div>
    );
};
