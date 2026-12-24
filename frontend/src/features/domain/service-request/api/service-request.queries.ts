import { useQuery, type UseQueryResult } from '@tanstack/react-query';

import { CustomAxiosError } from 'features/errors';

import {
    ServiceRequestDto,
    ServiceRequestsPageDto,
    ServiceRequestsSearchParams,
} from 'features/domain/service-request';
import { OPEN_SERVICE_REQUEST_STATUS_GROUPS } from 'features/domain/service-request-status';

import { serviceRequestApi } from './service-request.api';
import { serviceRequestKeysFactory } from './service-request.keys';

export const useServiceRequestQuery = (
    serviceRequestId: number | undefined,
): UseQueryResult<ServiceRequestDto, CustomAxiosError> =>
    useQuery({
        queryKey: serviceRequestKeysFactory.serviceRequest(serviceRequestId),
        placeholderData: undefined,
        queryFn: () => serviceRequestApi.get(serviceRequestId!),
        enabled: !!serviceRequestId,
    });

export const useServiceRequestsQuery = (
    params: ServiceRequestsSearchParams,
    enabled = true,
    refetchOnMount?: boolean | 'always',
): UseQueryResult<ServiceRequestsPageDto, CustomAxiosError> =>
    useQuery({
        queryKey: serviceRequestKeysFactory.serviceRequests(params),
        queryFn: () => serviceRequestApi.getAll(params),
        enabled,
        refetchOnMount,
    });

const OPEN_SERVICE_REQUESTS_COUNT_PARAMS: ServiceRequestsSearchParams = {
    requestStatusGroups: OPEN_SERVICE_REQUEST_STATUS_GROUPS,
    page: 1,
    pageSize: 1,
};
const OPEN_SERVICE_REQUESTS_COUNT_REFETCH_INTERVAL = 60_000;

export const useOpenServiceRequestsCountQuery = (): UseQueryResult<
    number,
    CustomAxiosError
> =>
    useQuery({
        queryKey: serviceRequestKeysFactory.serviceRequests(
            OPEN_SERVICE_REQUESTS_COUNT_PARAMS,
        ),
        queryFn: () =>
            serviceRequestApi.getAll(OPEN_SERVICE_REQUESTS_COUNT_PARAMS),
        select: ({ totalMatches }) => totalMatches,
        refetchInterval: OPEN_SERVICE_REQUESTS_COUNT_REFETCH_INTERVAL,
        meta: { silent: true },
    });
