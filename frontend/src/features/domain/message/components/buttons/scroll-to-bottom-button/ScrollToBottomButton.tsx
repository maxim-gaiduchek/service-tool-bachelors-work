import React from 'react';

import { DownOutlined } from '@ant-design/icons';
import { Badge, Button } from 'antd';
import { useTranslation } from 'react-i18next';

import { joinClassNames } from 'utils/class-names';

import { UNREAD_MESSAGES_OVERFLOW_COUNT } from 'features/domain/chat';

import styles from './ScrollToBottomButton.module.scss';

interface ScrollToBottomButtonProps {
    visible: boolean;
    count?: number;
    onClick: () => void;
    className?: string;
}

export const ScrollToBottomButton: React.FC<ScrollToBottomButtonProps> = ({
    visible,
    count,
    onClick,
    className,
}) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.container',
    });
    return (
        <div
            className={joinClassNames(
                styles.container,
                !visible && styles.hidden,
                className,
            )}
        >
            <Badge
                count={count}
                overflowCount={UNREAD_MESSAGES_OVERFLOW_COUNT}
                size="small"
            >
                <Button
                    shape="circle"
                    size="large"
                    icon={<DownOutlined />}
                    onClick={onClick}
                    tabIndex={visible ? undefined : -1}
                    aria-label={t('scrollToBottom')}
                    className={styles.button}
                />
            </Badge>
        </div>
    );
};
