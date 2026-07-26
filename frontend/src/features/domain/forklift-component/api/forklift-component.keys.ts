import { ForkliftComponentsSearchParams } from 'features/domain/forklift-component';

export const forkliftComponentKeysFactory = {
    all: () => ['forkliftComponents'] as const,
    forkliftComponents: (params: ForkliftComponentsSearchParams | undefined) =>
        [...forkliftComponentKeysFactory.all(), params] as const,
    forkliftComponent: (id: number | undefined) =>
        ['forkliftComponent', id] as const,
};
