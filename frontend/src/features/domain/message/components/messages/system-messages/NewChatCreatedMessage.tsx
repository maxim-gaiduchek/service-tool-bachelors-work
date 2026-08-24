import React, { forwardRef } from 'react';

import { useTranslation } from 'react-i18next';

import { SystemMessage, SystemMessageProps } from './SystemMessage';

export type NewChatCreatedMessageProps = Omit<SystemMessageProps, 'children'>;

export const NewChatCreatedMessage = forwardRef<
    HTMLDivElement,
    NewChatCreatedMessageProps
>((props, ref) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.container',
    });
    return (
        <SystemMessage ref={ref} {...props}>
            {t('chatCreated')}
        </SystemMessage>
    );
});
