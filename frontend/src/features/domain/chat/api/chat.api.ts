import { chatsClient } from 'features/api';
import { ChatDto, CreateServiceRequestChat } from 'features/domain/chat';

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

    createServiceRequestChat: async (dto: CreateServiceRequestChat) => {
        const { data } = await chatsClient.post<ChatDto>(
            `${URL}/service-requests`,
            dto,
        );
        return data;
    },
};
