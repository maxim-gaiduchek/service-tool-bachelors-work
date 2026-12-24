import {
    type MutationMeta,
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';

import { UpdateEntity } from 'features/common';
import { CustomAxiosError } from 'features/errors';

import { historyKeysFactory } from 'features/domain/history';
import {
    CloseServiceRequestDto,
    CreateEmergencyServiceRequestDto,
    CreateServiceRequestDto,
    ServiceRequestDto,
    UpdateServiceRequestDto,
    UpdateServiceRequestStatusDto,
} from 'features/domain/service-request';

import { serviceRequestApi } from './service-request.api';
import { serviceRequestKeysFactory } from './service-request.keys';

const updateCache = (
    queryClient: ReturnType<typeof useQueryClient>,
    serviceRequest: ServiceRequestDto,
) => {
    queryClient.setQueryData(
        serviceRequestKeysFactory.serviceRequest(serviceRequest.id),
        serviceRequest,
    );
    queryClient.invalidateQueries({
        queryKey: serviceRequestKeysFactory.all(),
    });
    queryClient.invalidateQueries({
        queryKey: historyKeysFactory.all(),
    });
};

export const useServiceRequestCreateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    ServiceRequestDto,
    CustomAxiosError,
    CreateServiceRequestDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: serviceRequestApi.create,
        onSuccess: (serviceRequest) => {
            updateCache(queryClient, serviceRequest);
        },
    });
};

export const useEmergencyServiceRequestCreateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    ServiceRequestDto,
    CustomAxiosError,
    CreateEmergencyServiceRequestDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: serviceRequestApi.createEmergency,
        onSuccess: (serviceRequest) => {
            updateCache(queryClient, serviceRequest);
        },
    });
};

export const useServiceRequestUpdateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    ServiceRequestDto,
    CustomAxiosError,
    UpdateEntity<UpdateServiceRequestDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: serviceRequestApi.update,
        onSuccess: (serviceRequest) => {
            updateCache(queryClient, serviceRequest);
        },
    });
};

export const useServiceRequestCloseMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    ServiceRequestDto,
    CustomAxiosError,
    UpdateEntity<CloseServiceRequestDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: serviceRequestApi.close,
        onSuccess: (serviceRequest) => {
            updateCache(queryClient, serviceRequest);
        },
    });
};

export const useServiceRequestUpdateStatusMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    ServiceRequestDto,
    CustomAxiosError,
    UpdateEntity<UpdateServiceRequestStatusDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: serviceRequestApi.updateStatus,
        onSuccess: (serviceRequest) => {
            updateCache(queryClient, serviceRequest);
        },
    });
};
