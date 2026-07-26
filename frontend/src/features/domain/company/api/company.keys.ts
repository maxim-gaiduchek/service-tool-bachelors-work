import { CompaniesSearchParams } from 'features/domain/company';

export const companyKeysFactory = {
    all: () => ['companies'] as const,
    companies: (params?: CompaniesSearchParams) =>
        [...companyKeysFactory.all(), params] as const,
    company: (id: number | undefined) => ['company', id] as const,
};
