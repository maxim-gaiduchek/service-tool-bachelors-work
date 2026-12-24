import { ServiceRequestsSearchParams } from 'features/domain/service-request';

export const serviceRequestKeysFactory = {
    all: () => ['serviceRequests'] as const,
    serviceRequests: (params: ServiceRequestsSearchParams | undefined) =>
        [...serviceRequestKeysFactory.all(), params] as const,
    details: () => ['serviceRequest'] as const,
    serviceRequest: (id: number | undefined) =>
        [...serviceRequestKeysFactory.details(), id] as const,
};
