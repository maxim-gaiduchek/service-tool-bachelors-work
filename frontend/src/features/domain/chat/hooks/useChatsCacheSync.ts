import { useEffect } from 'react';

import { useQueryClient } from '@tanstack/react-query';

import { useUser } from 'features/auth';
import { useChatsSubscription, useWebsocket } from 'features/websocket';

import { chatKeysFactory, upsertUserChat } from 'features/domain/chat';

export const useChatsCacheSync = (): void => {
    const queryClient = useQueryClient();
    const { user } = useUser();
    const { connectionId } = useWebsocket();

    useChatsSubscription((chat) => {
        if (user) {
            upsertUserChat(queryClient, user.id, chat);
        }
    });

    useEffect(() => {
        if (connectionId > 1) {
            queryClient.invalidateQueries({ queryKey: chatKeysFactory.all() });
        }
    }, [connectionId, queryClient]);
};
