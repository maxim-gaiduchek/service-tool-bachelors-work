import { useUser } from 'features/auth';
import { WebsocketUpdateHandler } from 'features/websocket';

import { ChatDto } from 'features/domain/chat';

import { useWebsocketSubscription } from './useWebsocketSubscription';

export const useChatsSubscription = (
    onUpdate: WebsocketUpdateHandler<ChatDto>,
): void => {
    const { user } = useUser();
    useWebsocketSubscription(
        user ? `/users/${user.id}/chats` : undefined,
        onUpdate,
    );
};
