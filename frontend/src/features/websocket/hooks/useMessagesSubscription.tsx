import { MessageDto } from 'features/domain/message';

import {
    useWebsocketSubscription,
    UseWebsocketSubscriptionHook,
} from './useWebsocketSubscription';

interface UseMessagesSubscriptionHook extends Omit<
    UseWebsocketSubscriptionHook<MessageDto>,
    'destination'
> {
    userId: number;
}

export const useMessagesSubscription = ({
    key,
    onUpdate,
    userId,
}: UseMessagesSubscriptionHook): void => {
    useWebsocketSubscription({
        destination: `/users/${userId}/messages`,
        key,
        onUpdate,
    });
};
