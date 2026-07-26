export const chatMemberKeysFactory = {
    all: () => ['chat-members'] as const,
    chatMember: (id: number | undefined) => ['chat-member', id] as const,
};
