import { UserSearchParams, UserSortVariant } from 'features/domain/user';
import { BasePageDto } from 'features/search';

import { ContactPersonDto } from './contact-person.dto';

export type ContactPeopleSortVariant = 'company' | 'location' | UserSortVariant;

export interface ContactPeopleSearchParams extends UserSearchParams<ContactPeopleSortVariant> {
    companyIds?: number[];
    locationIds?: number[];
}

export interface ContactPeoplePageDto extends BasePageDto {
    contactPeople: ContactPersonDto[];
}
