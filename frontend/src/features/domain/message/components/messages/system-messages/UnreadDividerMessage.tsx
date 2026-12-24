import React from 'react';

import { useTranslation } from 'react-i18next';

import { SystemMessage } from './SystemMessage';

export const UnreadDividerMessage: React.FC = () => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root.message.container',
    });
    return <SystemMessage withDivider>{t('newMessages')}</SystemMessage>;
};
