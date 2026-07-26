import { ServiceRequestStatusesSearchParams } from 'features/domain/service-request-status';

export const serviceRequestStatusKeysFactory = {
    all: () => ['requestStatuses'] as const,
    requestStatuses: (params: ServiceRequestStatusesSearchParams | undefined) =>
        [...serviceRequestStatusKeysFactory.all(), params] as const,
    requestStatus: (id: number) =>
        [...serviceRequestStatusKeysFactory.all(), id] as const,
};
