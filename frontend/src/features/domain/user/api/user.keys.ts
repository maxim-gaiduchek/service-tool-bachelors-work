export const userKeysFactory = {
    all: () => ['users'] as const,
    user: (id: number | undefined) => [...userKeysFactory.all(), id] as const,
};
