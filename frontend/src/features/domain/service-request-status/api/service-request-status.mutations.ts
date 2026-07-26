import {
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';
import { IdDto, UpdateEntity } from 'features/common';
import {
    CreateServiceRequestStatusDto,
    serviceRequestStatusApi,
    ServiceRequestStatusDto,
    UpdateServiceRequestStatusDefaultDto,
    UpdateServiceRequestStatusDto,
    UpdateServiceRequestStatusEmergencyDto,
} from 'features/domain/service-request-status';
import { CustomAxiosError } from 'features/errors';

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

export const useServiceRequestStatusCreateMutation = (): UseMutationResult<
    ServiceRequestStatusDto,
    CustomAxiosError,
    CreateServiceRequestStatusDto
> => {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: serviceRequestStatusApi.create,

        onSuccess: (created) => {
            updateCache(queryClient, created);
        },
    });
};

export const useServiceRequestStatusUpdateMutation = (): UseMutationResult<
    ServiceRequestStatusDto,
    CustomAxiosError,
    UpdateEntity<UpdateServiceRequestStatusDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: serviceRequestStatusApi.update,
        onSuccess: (updated) => {
            updateCache(queryClient, updated);
        },
    });
};

export const useServiceRequestStatusDefaultFlagUpdateMutation =
    (): UseMutationResult<
        ServiceRequestStatusDto,
        CustomAxiosError,
        UpdateEntity<UpdateServiceRequestStatusDefaultDto>
    > => {
        const queryClient = useQueryClient();
        return useMutation({
            mutationFn: serviceRequestStatusApi.updateDefaultFlag,
            onSuccess: (updated) => {
                updateCache(queryClient, updated);
            },
        });
    };

export const useServiceRequestStatusEmergencyFlagUpdateMutation =
    (): UseMutationResult<
        ServiceRequestStatusDto,
        CustomAxiosError,
        UpdateEntity<UpdateServiceRequestStatusEmergencyDto>
    > => {
        const queryClient = useQueryClient();
        return useMutation({
            mutationFn: serviceRequestStatusApi.updateEmergencyFlag,
            onSuccess: (updated) => {
                updateCache(queryClient, updated);
            },
        });
    };

export const useServiceRequestStatusDeleteMutation = (): UseMutationResult<
    void,
    CustomAxiosError,
    IdDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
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
