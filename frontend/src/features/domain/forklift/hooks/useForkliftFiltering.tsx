import { ForkliftsSearchParams } from 'features/domain/forklift';
import {
    FilteringConfig,
    useFiltering,
    UseFilteringProps,
} from 'features/search';

export type ForkliftFilteringConfig = FilteringConfig<ForkliftsSearchParams>;

export const useForkliftFiltering = ({
    mapper,
    ...filteringParams
}: UseFilteringProps<ForkliftsSearchParams> = {}) =>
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
                deleted: Boolean(searchParams.get('deleted') ?? undefined),
                manufacturerIds: searchParams
                    .getAll('manufacturerIds')
                    .map(Number),
                equipmentTypeIds: searchParams
                    .getAll('manufacturerIds')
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
