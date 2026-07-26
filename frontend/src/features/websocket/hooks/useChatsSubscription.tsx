import { ChatDto } from 'features/domain/chat';

import {
    useWebsocketSubscription,
    UseWebsocketSubscriptionHook,
} from './useWebsocketSubscription';

interface UseChatsSubscriptionHook extends Omit<
    UseWebsocketSubscriptionHook<ChatDto>,
    'destination'
> {
    userId: number;
}

export const useChatsSubscription = ({
    key,
    onUpdate,
    userId,
}: UseChatsSubscriptionHook): void => {
    useWebsocketSubscription({
        destination: `/users/${userId}/chats`,
        key,
        onUpdate,
    });
};
