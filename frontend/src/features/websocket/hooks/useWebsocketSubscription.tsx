import { useEffect, useRef } from 'react';

import { useWebsocket, WebsocketUpdateHandler } from 'features/websocket';

export interface UseWebsocketSubscriptionHook<TMessage = unknown> {
    destination: string | undefined;
    key: string;
    onUpdate: WebsocketUpdateHandler<TMessage>;
}

export const useWebsocketSubscription = <TMessage = unknown,>({
    destination,
    key,
    onUpdate,
}: UseWebsocketSubscriptionHook<TMessage>): void => {
    const { addListener } = useWebsocket();

    const onUpdateRef = useRef<WebsocketUpdateHandler<TMessage>>(onUpdate);

    useEffect(() => {
        onUpdateRef.current = onUpdate;
    }, [onUpdate]);

    useEffect(() => {
        if (!destination) {
            return;
        }
        const removeListener = addListener(destination, key, ((
            message,
            rawMessage,
        ) => {
            onUpdateRef.current(message as TMessage, rawMessage);
        }) as WebsocketUpdateHandler);

        return () => {
            removeListener();
        };
    }, [destination, key, addListener]);
};
