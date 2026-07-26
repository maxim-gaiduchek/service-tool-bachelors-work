import {
    useWebsocketSubscription,
    UseWebsocketSubscriptionHook,
} from './useWebsocketSubscription';

type UseMessageNotificationsSubscriptionHook<TMessage = unknown> = Omit<
    UseWebsocketSubscriptionHook<TMessage>,
    'destination'
>;

export const useMessageNotificationsSubscription = <TMessage = unknown,>({
    key,
    onUpdate,
}: UseMessageNotificationsSubscriptionHook<TMessage>): void => {
    useWebsocketSubscription({
        destination: '/messages/notifications',
        key,
        onUpdate,
    });
};
