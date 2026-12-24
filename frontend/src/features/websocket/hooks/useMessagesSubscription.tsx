import { useUser } from 'features/auth';
import { WebsocketUpdateHandler } from 'features/websocket';

import { MessageDto } from 'features/domain/message';

import { useWebsocketSubscription } from './useWebsocketSubscription';

export const useMessagesSubscription = (
    onUpdate: WebsocketUpdateHandler<MessageDto>,
): void => {
    const { user } = useUser();
    useWebsocketSubscription(
        user ? `/users/${user.id}/messages` : undefined,
        onUpdate,
    );
};
