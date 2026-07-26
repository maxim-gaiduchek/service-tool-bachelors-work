import { Role } from 'features/domain/user';
import { WorkersSearchParams } from 'features/domain/worker';
import {
    FilteringConfig,
    useFiltering,
    UseFilteringProps,
} from 'features/search';

export type WorkerFilteringConfig = FilteringConfig<WorkersSearchParams>;

export const useWorkerFiltering = ({
    mapper,
    ...filteringParams
}: UseFilteringProps<WorkersSearchParams> = {}) =>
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
                email: searchParams.get('email') ?? undefined,
                phone: searchParams.get('phone') ?? undefined,
                regionIds: searchParams.getAll('regionIds').map(Number),
                roles: searchParams
                    .getAll('roles')
                    .filter(Boolean)
                    .map((role) => role as Role),
            };
        },
    });
