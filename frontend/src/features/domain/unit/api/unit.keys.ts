import { QueryKey } from '@tanstack/react-query';

import { SortVariant } from 'features/search';

import { attachmentKeysFactory } from 'features/domain/attachment';
import { truckKeysFactory } from 'features/domain/truck';
import { UnitsSearchParams } from 'features/domain/unit';

export const unitKeysFactory = {
    all: () => ['units'] as const,

    units: <T extends SortVariant>(params: UnitsSearchParams<T> | undefined) =>
        [...unitKeysFactory.all(), params] as const,

    details: () => ['unit'] as const,
    unit: (id: number | undefined) =>
        [...unitKeysFactory.details(), id] as const,

    unitDocuments: (unitId: number | undefined) =>
        ['unit', unitId, 'documents'] as const, // TODO remove
};

export const getAllUnitsQueryKeys = (): QueryKey[] => [
    unitKeysFactory.all(),
    unitKeysFactory.details(),
    truckKeysFactory.all(),
    truckKeysFactory.details(),
    attachmentKeysFactory.all(),
    attachmentKeysFactory.details(),
];
