import { ModelsSearchParams } from 'features/domain/model';

export const modelKeysFactory = {
    all: () => ['models'] as const,
    models: (params: ModelsSearchParams | undefined) =>
        [...modelKeysFactory.all(), ...(params ? [params] : [])] as const,
    details: () => ['model'] as const,
    model: (id: number) => [...modelKeysFactory.details(), id] as const,
};
