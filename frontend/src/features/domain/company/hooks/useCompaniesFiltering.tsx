import { Dispatch, SetStateAction } from 'react';

import {
    FilteringConfig,
    useFiltering,
    UseFilteringProps,
} from 'features/search';

import { CompaniesSearchParams } from 'features/domain/company';

export interface CompaniesFilteringConfig {
    filterParams: CompaniesSearchParams;
    setFilterParams: Dispatch<SetStateAction<CompaniesSearchParams>>;
}

export type CompanyFilteringConfig = FilteringConfig<CompaniesSearchParams>;

export const useCompaniesFiltering = ({
    mapper,
    ...filteringParams
}: UseFilteringProps<CompaniesSearchParams> = {}): CompaniesFilteringConfig =>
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
                registrationNumber:
                    searchParams.get('registrationNumber') ?? undefined,
                deleted: searchParams.get('deleted') === 'true',
            };
        },
    });
