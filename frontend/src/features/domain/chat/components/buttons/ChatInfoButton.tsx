import React from 'react';

import { MoreOutlined } from '@ant-design/icons';
import { Button } from 'antd';
import { useTranslation } from 'react-i18next';

import { ChatDto, useChatInfoModal } from 'features/domain/chat';

interface ChatInfoButtonProps {
    chat: ChatDto;
    className?: string;
}

export const ChatInfoButton: React.FC<ChatInfoButtonProps> = ({
    chat,
    className,
}) => {
    const { t } = useTranslation('chats', { keyPrefix: 'modal.info' });
    const { modal, show } = useChatInfoModal({ chat });
    return (
        <>
            <Button
                type="text"
                shape="circle"
                icon={<MoreOutlined />}
                aria-label={t('title')}
                onClick={show}
                className={className}
            />
            {modal}
        </>
    );
};
