export const chatKeysFactory = {
    all: () => ['chats'] as const,
    userChats: (userId: number | undefined) =>
        [...chatKeysFactory.all(), 'user', userId] as const,
    serviceRequestChat: (serviceRequestId: number | undefined) =>
        ['chat', 'service-request', serviceRequestId] as const,
};
