import { useQuery, type UseQueryResult } from '@tanstack/react-query';

import { CustomAxiosError } from 'features/errors';

import {
    ServiceRequestTypeDto,
    ServiceRequestTypesSearchParams,
} from 'features/domain/service-request-type/dto';

import { serviceRequestTypeApi } from './service-request-type.api';
import { serviceRequestTypeKeysFactory } from './service-request-type.keys';

export const useServiceRequestTypeQuery = (
    id: number,
): UseQueryResult<ServiceRequestTypeDto, CustomAxiosError> =>
    useQuery({
        queryKey: serviceRequestTypeKeysFactory.requestType(id),
        placeholderData: undefined,
        queryFn: () => serviceRequestTypeApi.get(id),
    });

export const useServiceRequestTypesQuery = (
    params?: ServiceRequestTypesSearchParams,
): UseQueryResult<ServiceRequestTypeDto[], CustomAxiosError> =>
    useQuery({
        queryKey: serviceRequestTypeKeysFactory.all(),
        queryFn: () => serviceRequestTypeApi.getAll(params),
    });
