import { LocationsSearchParams } from 'features/domain/location';
import {
    FilteringConfig,
    useFiltering,
    UseFilteringProps,
} from 'features/search';

export type LocationFilteringConfig = FilteringConfig<LocationsSearchParams>;

export const useLocationFiltering = ({
    mapper,
    ...filteringParams
}: UseFilteringProps<LocationsSearchParams> = {}) =>
    useFiltering({
        ...filteringParams,
        mapper: (searchParams) => {
            if (mapper) {
                return mapper(searchParams);
            }
            return {
                ids: searchParams.getAll('ids').map(Number),
                createdAtMin: searchParams.get('createdAtMin') ?? undefined,
                createdAtMax: searchParams.get('createdAtMax') ?? undefined,
                updatedAtMin: searchParams.get('updatedAtMin') ?? undefined,
                updatedAtMax: searchParams.get('updatedAtMax') ?? undefined,
                name: searchParams.get('name') ?? undefined,
                address: searchParams.get('address') ?? undefined,
                deleted: Boolean(searchParams.get('deleted') ?? undefined),
                regionIds: searchParams.getAll('regionIds').map(Number),
                companyIds: searchParams.getAll('companyIds').map(Number),
            };
        },
    });
