import {
    FilteringConfig,
    useFiltering,
    UseFilteringProps,
} from 'features/search';

import { ServiceRequestsSearchParams } from 'features/domain/service-request';
import { ServiceRequestStatusGroup } from 'features/domain/service-request-status';

export type ServiceRequestFilteringConfig =
    FilteringConfig<ServiceRequestsSearchParams>;

export const useServiceRequestsFiltering = ({
    mapper,
    ...filteringParams
}: UseFilteringProps<ServiceRequestsSearchParams> = {}) =>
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
                preferredExecutionDateMin:
                    searchParams.get('preferredExecutionDateMin') ?? undefined,
                preferredExecutionDateMax:
                    searchParams.get('preferredExecutionDateMax') ?? undefined,
                preferredExecutionTimeMin:
                    searchParams.get('preferredExecutionTimeMin') ?? undefined,
                preferredExecutionTimeMax:
                    searchParams.get('preferredExecutionTimeMax') ?? undefined,
                requestTypeIds: searchParams
                    .getAll('requestTypeIds')
                    .map(Number),
                requestStatusIds: searchParams
                    .getAll('requestStatusIds')
                    .map(Number),
                requestStatusGroups: searchParams
                    .getAll('requestStatusGroups')
                    .map(
                        (group) =>
                            (group as ServiceRequestStatusGroup) ?? undefined,
                    )
                    .filter(Boolean),
                unitIds: searchParams.getAll('unitIds').map(Number),
                locationIds: searchParams.getAll('locationIds').map(Number),
                regionIds: searchParams.getAll('regionIds').map(Number),
                companyIds: searchParams.getAll('companyIds').map(Number),
                createdByContactPersonIds: searchParams
                    .getAll('createdByContactPersonIds')
                    .map(Number),
            };
        },
    });
