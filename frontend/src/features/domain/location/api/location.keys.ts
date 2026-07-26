import { LocationsSearchParams } from 'features/domain/location';

export const locationKeysFactory = {
    all: () => ['locations'] as const,
    locations: (params: LocationsSearchParams | undefined) =>
        [...locationKeysFactory.all(), params] as const,
    location: (id?: number) => ['location', id] as const,
};
