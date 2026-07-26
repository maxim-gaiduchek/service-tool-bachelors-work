import { ContractsSearchParams } from 'features/domain/contract';

export const contractKeysFactory = {
    all: () => ['contracts'] as const,
    contracts: (params: ContractsSearchParams | undefined) =>
        [...contractKeysFactory.all(), params] as const,
    contract: (id: number | undefined) => ['contract', id] as const,
};
