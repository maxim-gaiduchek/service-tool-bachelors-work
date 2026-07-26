import { ForkliftsSearchParams } from 'features/domain/forklift/dto';

export const forkliftKeysFactory = {
    all: () => ['forklifts'] as const,
    forklifts: (params: ForkliftsSearchParams | undefined) =>
        [...forkliftKeysFactory.all(), params] as const,
    forklift: (id: number | undefined) => ['forklift', id] as const,
};
