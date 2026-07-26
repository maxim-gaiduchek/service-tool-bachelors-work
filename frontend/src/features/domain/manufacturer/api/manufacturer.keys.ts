import { ManufacturersSearchParams } from 'features/domain/manufacturer';

export const manufacturerKeysFactory = {
    all: () => ['manufacturers'] as const,
    manufacturers: (params: ManufacturersSearchParams | undefined) =>
        [
            ...manufacturerKeysFactory.all(),
            ...(params ? [params] : []),
        ] as const,
    manufacturer: (id: number) => ['manufacturer', id] as const,
};
