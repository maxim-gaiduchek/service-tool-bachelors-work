import React, {
    PropsWithChildren,
    useCallback,
    useEffect,
    useMemo,
    useRef,
    useState,
} from 'react';

import { Client, Frame, IMessage, StompSubscription } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

import { createContext } from 'utils/create-context';

import { API } from 'features/api';
import { useAuthentication } from 'features/auth';

export type WebsocketUpdateHandler<TMessage = unknown> = (
    message: TMessage,
    rawMessage: IMessage,
) => void;

export interface DestinationListener {
    key: string;
    onUpdate: WebsocketUpdateHandler;
}

export interface DestinationState {
    stompSubscription?: StompSubscription;
    listeners: Map<string, WebsocketUpdateHandler>;
}

export interface WebsocketContextValue {
    isConnected: boolean;
    isLoading: boolean;
    connect: () => void;
    disconnect: () => Promise<void>;
    publish: <TBody = unknown>(
        destination: string,
        body?: TBody,
        headers?: Record<string, string>,
    ) => void;
    addListener: (
        destination: string,
        key: string,
        onUpdate: WebsocketUpdateHandler,
    ) => () => void;
}

const [useWebsocket, WebsocketProvider] = createContext<WebsocketContextValue>({
    contextDebugName: 'useWebsocket',
});

const Provider: React.FC<PropsWithChildren> = ({ children }) => {
    const { accessToken } = useAuthentication();

    const clientRef = useRef<Client | null>(null);
    const destinationsRef = useRef<Map<string, DestinationState>>(new Map());

    const [isConnected, setIsConnected] = useState(false);
    const [isLoading, setIsLoading] = useState(true);

    const getAuthorizationHeader = useCallback((): Record<string, string> => {
        if (!accessToken) {
            return {};
        }
        return {
            Authorization: `Bearer ${accessToken}`,
        };
    }, [accessToken]);

    const ensureClient = useCallback((): Client | null => {
        if (clientRef.current) {
            return clientRef.current;
        }
        const client = new Client({
            webSocketFactory: () => new SockJS(API.CHATS_WEBSOCKET),
            connectHeaders: getAuthorizationHeader(),
            reconnectDelay: 5000,
            heartbeatIncoming: 10000,
            heartbeatOutgoing: 10000,
            debug: (message) => {
                if (import.meta.env.DEV) {
                    console.log('[STOMP]', message);
                }
            },
            onConnect: () => {
                destinationsRef.current.forEach(
                    (destinationState, destination) => {
                        if (destinationState.stompSubscription) {
                            return;
                        }
                        const subscription = client.subscribe(
                            destination,
                            (message: IMessage) => {
                                try {
                                    const parsedBody = JSON.parse(message.body);
                                    destinationState.listeners.forEach(
                                        (listener) => {
                                            listener(parsedBody, message);
                                        },
                                    );
                                } catch (error) {
                                    if (import.meta.env.DEV) {
                                        console.error(
                                            `Failed to parse websocket message for destination ${destination}`,
                                            error,
                                        );
                                    }
                                }
                            },
                            getAuthorizationHeader(),
                        );
                        destinationState.stompSubscription = subscription;
                    },
                );
                setIsConnected(true);
                setIsLoading(false);
            },
            onDisconnect: () => {
                setIsConnected(false);
                setIsLoading(false);
            },
            onStompError: (frame: Frame) => {
                if (import.meta.env.DEV) {
                    console.error('[STOMP ERROR]', frame.headers.message);
                    console.error('[STOMP ERROR BODY]', frame.body);
                }
            },
            onWebSocketClose: () => {
                setIsConnected(false);
                setIsLoading(false);
                destinationsRef.current.forEach((destinationState) => {
                    destinationState.stompSubscription = undefined;
                });
            },
            onWebSocketError: (event: Event) => {
                if (import.meta.env.DEV) {
                console.error('[WS ERROR]', event);
                }
            },
        });
        clientRef.current = client;
        return client;
    }, [getAuthorizationHeader]);

    const connect = useCallback(() => {
        if (!accessToken) {
            return;
        }
        const client = ensureClient();
        if (!client || client.active) {
            return;
        }
        client.configure({
            connectHeaders: getAuthorizationHeader(),
        });
        client.activate();
    }, [accessToken, ensureClient, getAuthorizationHeader]);

    const disconnect = useCallback(async () => {
        const client = clientRef.current;
        destinationsRef.current.forEach((destinationState) => {
            destinationState.stompSubscription?.unsubscribe();
            destinationState.stompSubscription = undefined;
        });
        if (client) {
            await client.deactivate();
            clientRef.current = null;
        }
        setIsConnected(false);
    }, []);

    const subscribeDestinationIfNeeded = useCallback(
        (destination: string) => {
            const client = clientRef.current;
            const destinationState = destinationsRef.current.get(destination);
            if (!client || !client.connected || !destinationState) {
                return;
            }
            if (destinationState.stompSubscription) {
                return;
            }
            const subscription = client.subscribe(
                destination,
                (message: IMessage) => {
                    try {
                        const parsedBody = JSON.parse(message.body);

                        destinationState.listeners.forEach((listener) => {
                            listener(parsedBody, message);
                        });
                    } catch (error) {
                        if (import.meta.env.DEV) {
                            console.error(
                                `Failed to parse websocket message for destination ${destination}`,
                                error,
                            );
                        }
                    }
                },
                getAuthorizationHeader(),
            );
            destinationState.stompSubscription = subscription;
        },
        [getAuthorizationHeader],
    );

    const unsubscribeDestinationIfNeeded = useCallback(
        (destination: string) => {
            const destinationState = destinationsRef.current.get(destination);
            if (!destinationState) {
                return;
            }
            if (destinationState.listeners.size > 0) {
                return;
            }
            destinationState.stompSubscription?.unsubscribe();
            destinationsRef.current.delete(destination);
        },
        [],
    );

    const addListener = useCallback(
        (
            destination: string,
            key: string,
            onUpdate: WebsocketUpdateHandler,
        ): (() => void) => {
            let destinationState = destinationsRef.current.get(destination);
            if (!destinationState) {
                destinationState = {
                    stompSubscription: undefined,
                    listeners: new Map(),
                };
                destinationsRef.current.set(destination, destinationState);
            }
            destinationState.listeners.set(key, onUpdate);
            subscribeDestinationIfNeeded(destination);

            return () => {
                const currentDestinationState =
                    destinationsRef.current.get(destination);

                if (!currentDestinationState) {
                    return;
                }

                currentDestinationState.listeners.delete(key);
                unsubscribeDestinationIfNeeded(destination);
            };
        },
        [subscribeDestinationIfNeeded, unsubscribeDestinationIfNeeded],
    );

    const publish = useCallback(
        <TBody,>(
            destination: string,
            body?: TBody,
            headers?: Record<string, string>,
        ) => {
            const client = clientRef.current;
            if (!client?.connected) {
                console.warn(
                    `Cannot publish to ${destination}: websocket is not connected`,
                );
                return;
            }
            client.publish({
                destination,
                body: body ? JSON.stringify(body) : undefined,
                headers: {
                    ...getAuthorizationHeader(),
                    ...headers,
                },
            });
        },
        [getAuthorizationHeader],
    );

    useEffect(() => {
        if (!accessToken) {
            disconnect();
            return;
        }
        connect();

        return () => {
            disconnect();
        };
    }, [accessToken, connect, disconnect]);

    useEffect(() => {
        if (!accessToken) {
            return;
        }
        const client = clientRef.current;
        if (!client) {
            return;
        }
        if (!client.connected && !client.active) {
            connect();
            return;
        }
        if (client.connected) {
            disconnect().then(() => {
                connect();
            });
        }
    }, [accessToken, connect, disconnect]);

    const value = useMemo<WebsocketContextValue>(
        () => ({
            isConnected,
            isLoading,
            connect,
            disconnect,
            publish,
            addListener,
        }),
        [isConnected, isLoading, connect, disconnect, publish, addListener],
    );

    return <WebsocketProvider value={value}>{children}</WebsocketProvider>;
};

export { Provider as WebsocketProvider };
export { useWebsocket };
