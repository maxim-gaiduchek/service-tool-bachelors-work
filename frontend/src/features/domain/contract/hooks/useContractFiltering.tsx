import {
    FilteringConfig,
    useFiltering,
    UseFilteringProps,
} from 'features/search';

import {
    ContractsSearchParams,
    UNIT_OWNERSHIP_TYPES,
    UnitOwnershipType,
} from 'features/domain/contract';

export type ContractFilteringConfig = FilteringConfig<ContractsSearchParams>;

export const useContractFiltering = ({
    mapper,
    ...filteringParams
}: UseFilteringProps<ContractsSearchParams> = {}) =>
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
                contractNumber: searchParams.get('contractNumber') ?? undefined,
                contractStartDateMin:
                    searchParams.get('contractStartDateMin') ?? undefined,
                contractStartDateMax:
                    searchParams.get('contractStartDateMax') ?? undefined,
                contractEndDateMin:
                    searchParams.get('contractEndDateMin') ?? undefined,
                contractEndDateMax:
                    searchParams.get('contractEndDateMax') ?? undefined,
                ownershipTypes: searchParams
                    .getAll('ownershipTypes')
                    .filter((type): type is UnitOwnershipType =>
                        (UNIT_OWNERSHIP_TYPES as readonly string[]).includes(
                            type,
                        ),
                    ),
                companyIds: searchParams.getAll('companyIds').map(Number),
            };
        },
    });
