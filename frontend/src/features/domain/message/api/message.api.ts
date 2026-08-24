import { AxiosProgressEvent } from 'axios';
import { UUID } from 'node:crypto';

import { chatsClient } from 'features/api';

import { ChatHistoryType } from 'features/domain/chat';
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

    uploadMessageDocument: async ({
        messageId,
        messageTemporaryId,
        file,
        onUploadProgress,
    }: {
        messageId: UUID;
        messageTemporaryId: UUID;
        file: File;
        onUploadProgress?: (event: AxiosProgressEvent) => void;
    }) => {
        const formData = new FormData();

        formData.append(
            'dto',
            new Blob([JSON.stringify({ temporaryId: messageTemporaryId })], {
                type: 'application/json',
            }),
        );
        formData.append('file', file);

        const { data } = await chatsClient.post<MessageDto>(
            `${URL}/messages/${messageId}/documents`,
            formData,
            {
                headers: {
                    'Content-Type': 'multipart/form-data',
                },
                onUploadProgress,
            },
        );
        return data;
    },
};
