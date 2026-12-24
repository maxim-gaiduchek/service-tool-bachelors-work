import { TrucksSearchParams } from 'features/domain/truck';

export const truckKeysFactory = {
    all: () => ['trucks'] as const,
    trucks: (params: TrucksSearchParams | undefined) =>
        [...truckKeysFactory.all(), params] as const,
    details: () => ['truck'] as const,
    truck: (id: number | undefined) =>
        [...truckKeysFactory.details(), id] as const,
};
