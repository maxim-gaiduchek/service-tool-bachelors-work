import React from 'react';

import { useTranslation } from 'react-i18next';

import { PageHeader } from 'components/text';

interface ChatsPageHeaderProps {
    activeChatTitle: string | undefined;
}

export const ChatsPageHeader: React.FC<ChatsPageHeaderProps> = ({
    activeChatTitle,
}) => {
    const { t } = useTranslation('chats', {
        keyPrefix: 'page.root',
    });
    return (
        <PageHeader
            title={t('title')}
            path
            extraPath={
                activeChatTitle ? [{ path: activeChatTitle }] : undefined
            }
        />
    );
};
