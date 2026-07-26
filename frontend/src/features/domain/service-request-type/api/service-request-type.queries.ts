import { useQuery, type UseQueryResult } from '@tanstack/react-query';
import {
    ServiceRequestTypeDto,
    ServiceRequestTypesSearchParams,
} from 'features/domain/service-request-type/dto';
import { CustomAxiosError } from 'features/errors';

import { serviceRequestTypeApi } from './service-request-type.api';
import { serviceRequestTypeKeysFactory } from './service-request-type.keys';

export const useServiceRequestTypeQuery = (
    id: number,
): UseQueryResult<ServiceRequestTypeDto, CustomAxiosError> =>
    useQuery({
        queryKey: serviceRequestTypeKeysFactory.requestType(id),
        queryFn: () => serviceRequestTypeApi.get(id),
    });

export const useServiceRequestTypesQuery = (
    params?: ServiceRequestTypesSearchParams,
): UseQueryResult<ServiceRequestTypeDto[], CustomAxiosError> =>
    useQuery({
        queryKey: serviceRequestTypeKeysFactory.all(),
        queryFn: () => serviceRequestTypeApi.getAll(params),
    });
