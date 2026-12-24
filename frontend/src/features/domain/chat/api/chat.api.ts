import { chatsClient } from 'features/api';
import type { UUID } from 'features/common';

import { ChatDto, CreateChatDto, UpdateChatDto } from 'features/domain/chat';

const URL = '/chats';

export const chatApi = {
    getUserChats: async (userId: number) => {
        const { data } = await chatsClient.get<ChatDto[]>(
            `${URL}/users/${userId}`,
        );
        return data;
    },

    getServiceRequestChat: async (serviceRequestId: number) => {
        const { data } = await chatsClient.get<ChatDto>(
            `${URL}/service-requests/${serviceRequestId}`,
        );
        return data;
    },

    create: async (dto: CreateChatDto) => {
        const { data } = await chatsClient.post<ChatDto>(URL, dto);
        return data;
    },

    update: async (id: UUID, dto: UpdateChatDto) => {
        const { data } = await chatsClient.put<ChatDto>(`${URL}/${id}`, dto);
        return data;
    },
};
