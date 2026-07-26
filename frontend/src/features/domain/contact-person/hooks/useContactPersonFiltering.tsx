import { ContactPeopleSearchParams } from 'features/domain/contact-person';
import {
    FilteringConfig,
    useFiltering,
    UseFilteringProps,
} from 'features/search';

export type ContactPersonFilteringConfig =
    FilteringConfig<ContactPeopleSearchParams>;

export const useContactPersonFiltering = ({
    mapper,
    ...filteringParams
}: UseFilteringProps<ContactPeopleSearchParams> = {}) =>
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
                companyIds: searchParams.getAll('companyIds').map(Number),
                locationIds: searchParams.getAll('locationIds').map(Number),
            };
        },
    });
