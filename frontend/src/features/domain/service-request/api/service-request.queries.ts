import { useQuery, type UseQueryResult } from '@tanstack/react-query';
import {
    ServiceRequestDto,
    ServiceRequestsPageDto,
    ServiceRequestsSearchParams,
} from 'features/domain/service-request';
import { CustomAxiosError } from 'features/errors';

import { serviceRequestApi } from './service-request.api';
import { serviceRequestKeysFactory } from './service-request.keys';

export const useServiceRequestQuery = (
    serviceRequestId: number | undefined,
): UseQueryResult<ServiceRequestDto, CustomAxiosError> =>
    useQuery({
        queryKey: serviceRequestKeysFactory.serviceRequest(serviceRequestId),
        queryFn: () => serviceRequestApi.get(serviceRequestId!),
        enabled: !!serviceRequestId,
    });

export const useServiceRequestsQuery = (
    params: ServiceRequestsSearchParams,
    enabled = true,
): UseQueryResult<ServiceRequestsPageDto, CustomAxiosError> =>
    useQuery({
        queryKey: serviceRequestKeysFactory.serviceRequests(params),
        queryFn: () => serviceRequestApi.getAll(params),
        enabled,
    });
