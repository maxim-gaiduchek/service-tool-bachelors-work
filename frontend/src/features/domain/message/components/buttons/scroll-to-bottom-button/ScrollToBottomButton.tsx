import React from 'react';

import { DownOutlined } from '@ant-design/icons';
import { FloatButton, FloatButtonProps } from 'antd';

import { useUnreadMessagesCountBadgeProps } from 'features/domain/chat';

import styles from './ScrollToBottomButton.module.scss';

interface ScrollToBottomButtonProps extends FloatButtonProps {
    visible: boolean;
}

export const ScrollToBottomButton: React.FC<ScrollToBottomButtonProps> = ({
    visible,
    ...props
}) => {
    const badgeProps = useUnreadMessagesCountBadgeProps({
        key: 'scrollToBottomButton',
    });

    return (
        <FloatButton
            className={`${styles.button} ${
                visible ? styles.visible : styles.hidden
            }`}
            icon={<DownOutlined />}
            {...props}
            badge={badgeProps}
        />
    );
};
