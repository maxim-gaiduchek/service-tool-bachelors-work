import { chatsClient } from 'features/api';
import { ChatHistoryType } from 'features/domain/chat';
import { MessageDto } from 'features/domain/message';
import { UUID } from 'node:crypto';

const URL = '/chats';

export const messageApi = {
    getChatHistory: async (
        chatId: UUID,
        historyType: ChatHistoryType,
        offset?: string,
    ) => {
        const { data } = await chatsClient.get<MessageDto[]>(
            `${URL}/${chatId}/messages/history`,
            {
                params: {
                    historyType,
                    offset,
                },
            },
        );

        return data;
    },
};
