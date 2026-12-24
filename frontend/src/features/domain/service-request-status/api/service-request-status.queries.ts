import { useQuery, type UseQueryResult } from '@tanstack/react-query';

import { CustomAxiosError } from 'features/errors';

import {
    serviceRequestStatusApi,
    ServiceRequestStatusDto,
    ServiceRequestStatusesSearchParams,
    serviceRequestStatusKeysFactory,
} from 'features/domain/service-request-status';

export const useServiceRequestStatusQuery = (
    id: number,
): UseQueryResult<ServiceRequestStatusDto, CustomAxiosError> =>
    useQuery({
        queryKey: serviceRequestStatusKeysFactory.requestStatus(id),
        placeholderData: undefined,
        queryFn: () => serviceRequestStatusApi.get(id),
    });

export const useServiceRequestStatusesQuery = (
    params?: ServiceRequestStatusesSearchParams,
): UseQueryResult<ServiceRequestStatusDto[], CustomAxiosError> =>
    useQuery({
        queryKey: serviceRequestStatusKeysFactory.requestStatuses(params),
        queryFn: () => serviceRequestStatusApi.getAll(params),
    });
