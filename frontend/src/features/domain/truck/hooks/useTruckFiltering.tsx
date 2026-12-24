import {
    FilteringConfig,
    useFiltering,
    UseFilteringProps,
} from 'features/search';

import { TrucksSearchParams } from 'features/domain/truck';

export type TruckFilteringConfig = FilteringConfig<TrucksSearchParams>;

export const useTruckFiltering = ({
    mapper,
    ...filteringParams
}: UseFilteringProps<TrucksSearchParams> = {}) =>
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
                serialNumber: searchParams.get('serialNumber') ?? undefined,
                model: searchParams.get('model') ?? undefined,
                yearOfProductionMin: searchParams.get('yearOfProductionMin')
                    ? Number(searchParams.get('yearOfProductionMin'))
                    : undefined,
                yearOfProductionMax: searchParams.get('yearOfProductionMax')
                    ? Number(searchParams.get('yearOfProductionMax'))
                    : undefined,
                deleted: searchParams.get('deleted') === 'true',
                manufacturerIds: searchParams
                    .getAll('manufacturerIds')
                    .map(Number),
                modelIds: searchParams.getAll('modelIds').map(Number),
                equipmentTypeIds: searchParams
                    .getAll('equipmentTypeIds')
                    .map(Number),
                contractIds: searchParams.getAll('contractIds').map(Number),
                companyIds: searchParams.getAll('companyIds').map(Number),
                locationIds: searchParams.getAll('locationIds').map(Number),
                regionIds: searchParams.getAll('regionIds').map(Number),
                operatingHoursMin: searchParams.get('operatingHoursMin')
                    ? Number(searchParams.get('operatingHoursMin'))
                    : undefined,
                operatingHoursMax: searchParams.get('operatingHoursMax')
                    ? Number(searchParams.get('operatingHoursMax'))
                    : undefined,
            };
        },
    });
