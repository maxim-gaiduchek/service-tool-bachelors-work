import React, { forwardRef } from 'react';

import { useTranslation } from 'react-i18next';

import { SystemMessage, SystemMessageProps } from './SystemMessage';

export type UnreadDividerMessageProps = Omit<SystemMessageProps, 'children'>;

export const UnreadDividerMessage = forwardRef<
    HTMLDivElement,
    UnreadDividerMessageProps
>(({ withDivider = true, ...props }, ref) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.container',
    });
    return (
        <SystemMessage ref={ref} {...props} withDivider={withDivider}>
            {t('newMessages')}
        </SystemMessage>
    );
});
