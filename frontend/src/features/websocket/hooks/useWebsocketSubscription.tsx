import { useEffect, useRef } from 'react';

import { useWebsocket, WebsocketUpdateHandler } from 'features/websocket';

export const useWebsocketSubscription = <TMessage = unknown,>(
    destination: string | undefined,
    onUpdate: WebsocketUpdateHandler<TMessage>,
): void => {
    const { addListener } = useWebsocket();

    const onUpdateRef = useRef(onUpdate);

    useEffect(() => {
        onUpdateRef.current = onUpdate;
    }, [onUpdate]);

    useEffect(() => {
        if (!destination) {
            return undefined;
        }
        return addListener(destination, (message, rawMessage) =>
            onUpdateRef.current(message as TMessage, rawMessage),
        );
    }, [destination, addListener]);
};
