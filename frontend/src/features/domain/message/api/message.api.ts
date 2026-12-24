import { chatsClient } from 'features/api';
import type { UUID } from 'features/common';

import { ChatHistoryType } from 'features/domain/chat';
import { UploadedDocumentPartDto } from 'features/domain/document';
import { MessageDto, SendMessageDto } from 'features/domain/message';

const URL = '/chats';

export const messageApi = {
    save: async (dto: SendMessageDto) => {
        const { data } = await chatsClient.post<MessageDto>(
            `${URL}/messages`,
            dto,
        );
        return data;
    },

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

    completeDocumentUpload: async (
        messageId: UUID,
        documentId: number,
        parts: UploadedDocumentPartDto[],
    ) => {
        await chatsClient.post(
            `${URL}/messages/${messageId}/documents/${documentId}/complete`,
            { parts },
        );
    },
};
