import { UnitsSearchParams } from 'features/domain/unit';
import { SortVariant } from 'features/search';

export const unitKeysFactory = {
    all: () => ['units'] as const,

    units: <T extends SortVariant>(params: UnitsSearchParams<T> | undefined) =>
        [...unitKeysFactory.all(), params] as const,

    unit: (id: number | undefined) => ['unit', id] as const,

    unitDocuments: (unitId: number | undefined) =>
        ['unit', unitId, 'documents'] as const, // TODO remove
};
