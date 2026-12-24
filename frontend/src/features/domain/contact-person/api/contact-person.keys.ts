import { ContactPeopleSearchParams } from 'features/domain/contact-person';

export const contactPersonKeysFactory = {
    all: () => ['contact-people'] as const,
    contactPeople: (params: ContactPeopleSearchParams | undefined) =>
        [...contactPersonKeysFactory.all(), params] as const,
    details: () => ['contact-person'] as const,
    contactPerson: (id: number | undefined) =>
        [...contactPersonKeysFactory.details(), id] as const,
};
