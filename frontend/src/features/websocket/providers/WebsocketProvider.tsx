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

import { API, getAccessToken } from 'features/api';
import { isJwtExpiring, refreshToken, useAuthentication } from 'features/auth';
import { ErrorDto, useErrorHandler } from 'features/errors';

const RECONNECT_DELAY = 5000;
const HEARTBEAT_INTERVAL = 10000;

export type WebsocketUpdateHandler<TMessage = unknown> = (
    message: TMessage,
    rawMessage: IMessage,
) => void;

interface DestinationState {
    stompSubscription?: StompSubscription;
    listeners: Set<WebsocketUpdateHandler>;
}

export interface WebsocketContextValue {
    isConnected: boolean;
    isConnecting: boolean;
    isError: boolean;
    connectionId: number;
    publish: <TBody = unknown>(destination: string, body?: TBody) => boolean;
    addListener: (
        destination: string,
        onUpdate: WebsocketUpdateHandler,
    ) => () => void;
}

const [useWebsocket, WebsocketContextProvider] =
    createContext<WebsocketContextValue>({
        contextDebugName: 'useWebsocket',
    });

const buildAuthorizationHeader = (
    accessToken: string | undefined,
): Record<string, string> =>
    accessToken ? { Authorization: `Bearer ${accessToken}` } : {};

const parseErrorDto = (frame: Frame): ErrorDto | undefined => {
    try {
        const body = JSON.parse(frame.body);
        return body && typeof body === 'object' && 'code' in body
            ? (body as ErrorDto)
            : undefined;
    } catch {
        return undefined;
    }
};

const subscribeDestination = (
    client: Client,
    destination: string,
    destinationState: DestinationState,
) => {
    // eslint-disable-next-line no-param-reassign
    destinationState.stompSubscription = client.subscribe(
        destination,
        (message: IMessage) => {
            let body: unknown;
            try {
                body = JSON.parse(message.body);
            } catch (error) {
                if (import.meta.env.DEV) {
                    console.error(
                        `Failed to parse websocket message for ${destination}`,
                        error,
                    );
                }
                return;
            }
            destinationState.listeners.forEach((listener) =>
                listener(body, message),
            );
        },
    );
};

const Provider: React.FC<PropsWithChildren> = ({ children }) => {
    const { accessToken } = useAuthentication();
    const { processErrorDto } = useErrorHandler();

    const accessTokenRef = useRef(accessToken);
    const processErrorDtoRef = useRef(processErrorDto);
    const clientRef = useRef<Client | null>(null);
    const destinationsRef = useRef<Map<string, DestinationState>>(new Map());

    const [isConnected, setIsConnected] = useState(false);
    const [isConnecting, setIsConnecting] = useState(false);
    const [isError, setIsError] = useState(false);
    const [connectionId, setConnectionId] = useState(0);

    useEffect(() => {
        accessTokenRef.current = accessToken;
        processErrorDtoRef.current = processErrorDto;
    }, [accessToken, processErrorDto]);

    const isAuthenticated = !!accessToken;

    useEffect(() => {
        if (!isAuthenticated) {
            return undefined;
        }

        const destinations = destinationsRef.current;
        let deactivating = false;

        const client = new Client({
            webSocketFactory: () => new SockJS(API.CHATS_WEBSOCKET),
            reconnectDelay: RECONNECT_DELAY,
            heartbeatIncoming: HEARTBEAT_INTERVAL,
            heartbeatOutgoing: HEARTBEAT_INTERVAL,
            beforeConnect: async (stompClient) => {
                setIsConnecting(true);
                // the server checks the token only on CONNECT
                const currentToken = getAccessToken();
                if (currentToken && isJwtExpiring(currentToken)) {
                    await refreshToken().catch(() => undefined);
                }
                // eslint-disable-next-line no-param-reassign
                stompClient.connectHeaders = buildAuthorizationHeader(
                    getAccessToken() ?? accessTokenRef.current,
                );
            },
            debug: (message) => {
                if (import.meta.env.DEV) {
                    console.debug(
                        '[STOMP]',
                        message.replace(
                            /(authorization:)[^\r\n]*/gi,
                            '$1 [hidden]',
                        ),
                    );
                }
            },
            onConnect: () => {
                destinations.forEach((destinationState, destination) =>
                    subscribeDestination(client, destination, destinationState),
                );
                setIsConnected(true);
                setIsConnecting(false);
                setIsError(false);
                setConnectionId((current) => current + 1);
            },
            onStompError: (frame: Frame) => {
                const errorDto = parseErrorDto(frame);
                if (errorDto) {
                    processErrorDtoRef.current(errorDto);
                } else if (import.meta.env.DEV) {
                    console.error('[STOMP ERROR]', frame.headers.message);
                }
            },
            onWebSocketClose: () => {
                destinations.forEach((destinationState) => {
                    // eslint-disable-next-line no-param-reassign
                    destinationState.stompSubscription = undefined;
                });
                setIsConnected(false);
                setIsConnecting(false);
                if (!deactivating) {
                    setIsError(true);
                }
            },
        });

        clientRef.current = client;
        client.activate();

        return () => {
            deactivating = true;
            clientRef.current = null;
            client.deactivate();
            setIsConnected(false);
            setIsConnecting(false);
            setIsError(false);
        };
    }, [isAuthenticated]);

    const addListener = useCallback(
        (destination: string, onUpdate: WebsocketUpdateHandler) => {
            const destinations = destinationsRef.current;
            let destinationState = destinations.get(destination);
            if (!destinationState) {
                destinationState = { listeners: new Set() };
                destinations.set(destination, destinationState);
            }
            destinationState.listeners.add(onUpdate);

            const client = clientRef.current;
            if (client?.connected && !destinationState.stompSubscription) {
                subscribeDestination(client, destination, destinationState);
            }

            return () => {
                const currentState = destinations.get(destination);
                if (!currentState) {
                    return;
                }
                currentState.listeners.delete(onUpdate);
                if (currentState.listeners.size > 0) {
                    return;
                }
                if (clientRef.current?.connected) {
                    currentState.stompSubscription?.unsubscribe();
                }
                destinations.delete(destination);
            };
        },
        [],
    );

    const publish = useCallback(
        <TBody,>(destination: string, body?: TBody): boolean => {
            const client = clientRef.current;
            if (!client?.connected) {
                return false;
            }
            client.publish({
                destination,
                body: body === undefined ? undefined : JSON.stringify(body),
                headers: buildAuthorizationHeader(
                    getAccessToken() ?? accessTokenRef.current,
                ),
            });
            return true;
        },
        [],
    );

    const value = useMemo<WebsocketContextValue>(
        () => ({
            isConnected,
            isConnecting,
            isError,
            connectionId,
            publish,
            addListener,
        }),
        [
            isConnected,
            isConnecting,
            isError,
            connectionId,
            publish,
            addListener,
        ],
    );

    return (
        <WebsocketContextProvider value={value}>
            {children}
        </WebsocketContextProvider>
    );
};

export { Provider as WebsocketProvider };
export { useWebsocket };
