import {
    type MutationMeta,
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';

import { IdDto, UpdateEntity } from 'features/common';
import { CustomAxiosError } from 'features/errors';

import {
    CreateServiceRequestStatusDto,
    serviceRequestStatusApi,
    ServiceRequestStatusDto,
    UpdateServiceRequestStatusDefaultDto,
    UpdateServiceRequestStatusDto,
    UpdateServiceRequestStatusEmergencyDto,
} from 'features/domain/service-request-status';

import { serviceRequestStatusKeysFactory } from './service-request-status.keys';

const updateCache = (
    queryClient: ReturnType<typeof useQueryClient>,
    entity: ServiceRequestStatusDto,
) => {
    queryClient.setQueryData(
        serviceRequestStatusKeysFactory.requestStatus(entity.id),
        entity,
    );

    queryClient.invalidateQueries({
        queryKey: serviceRequestStatusKeysFactory.all(),
    });
};

export const useServiceRequestStatusCreateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    ServiceRequestStatusDto,
    CustomAxiosError,
    CreateServiceRequestStatusDto
> => {
    const queryClient = useQueryClient();

    return useMutation({
        meta,
        mutationFn: serviceRequestStatusApi.create,

        onSuccess: (created) => {
            updateCache(queryClient, created);
        },
    });
};

export const useServiceRequestStatusUpdateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    ServiceRequestStatusDto,
    CustomAxiosError,
    UpdateEntity<UpdateServiceRequestStatusDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: serviceRequestStatusApi.update,
        onSuccess: (updated) => {
            updateCache(queryClient, updated);
        },
    });
};

export const useServiceRequestStatusDefaultFlagUpdateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    ServiceRequestStatusDto,
    CustomAxiosError,
    UpdateEntity<UpdateServiceRequestStatusDefaultDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: serviceRequestStatusApi.updateDefaultFlag,
        onSuccess: (updated) => {
            updateCache(queryClient, updated);
        },
    });
};

export const useServiceRequestStatusEmergencyFlagUpdateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    ServiceRequestStatusDto,
    CustomAxiosError,
    UpdateEntity<UpdateServiceRequestStatusEmergencyDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: serviceRequestStatusApi.updateEmergencyFlag,
        onSuccess: (updated) => {
            updateCache(queryClient, updated);
        },
    });
};

export const useServiceRequestStatusDeleteMutation = (
    meta?: MutationMeta,
): UseMutationResult<void, CustomAxiosError, IdDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: serviceRequestStatusApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.removeQueries({
                queryKey: serviceRequestStatusKeysFactory.requestStatus(id),
            });
            queryClient.invalidateQueries({
                queryKey: serviceRequestStatusKeysFactory.all(),
            });
        },
    });
};
