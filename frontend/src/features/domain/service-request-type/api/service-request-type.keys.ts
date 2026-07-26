import { ServiceRequestTypesSearchParams } from 'features/domain/service-request-type/dto/service-request-type-search.dto';

export const serviceRequestTypeKeysFactory = {
    all: () => ['requestTypes'] as const,

    requestTypes: (params?: ServiceRequestTypesSearchParams) =>
        [...serviceRequestTypeKeysFactory.all(), params] as const,

    requestType: (id: number) =>
        [...serviceRequestTypeKeysFactory.all(), id] as const,
};
