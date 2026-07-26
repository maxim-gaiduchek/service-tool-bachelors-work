import { RegionsSearchParams } from 'features/domain/region';

export const regionKeysFactory = {
    all: () => ['regions'] as const,
    regions: (params?: RegionsSearchParams) =>
        [...regionKeysFactory.all(), params] as const,
    region: (id?: number) => ['region', id] as const,
};
