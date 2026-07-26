import { ServiceRequestsSearchParams } from 'features/domain/service-request';

export const serviceRequestKeysFactory = {
    all: () => ['serviceRequests'] as const,
    serviceRequests: (params: ServiceRequestsSearchParams | undefined) =>
        [...serviceRequestKeysFactory.all(), params] as const,
    serviceRequest: (id: number | undefined) => ['serviceRequest', id] as const,
};
