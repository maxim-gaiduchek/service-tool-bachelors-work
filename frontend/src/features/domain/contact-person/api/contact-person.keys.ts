import { ContactPeopleSearchParams } from 'features/domain/contact-person';

export const contactPersonKeysFactory = {
    all: () => ['contact-people'] as const,
    contactPeople: (params: ContactPeopleSearchParams | undefined) =>
        [...contactPersonKeysFactory.all(), params] as const,
    contactPerson: (id: number | undefined) => ['contact-person', id] as const,
};
