import {
    type MutationMeta,
    useMutation,
    UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';

import { IdDto, UpdateEntity } from 'features/common';
import { CustomAxiosError } from 'features/errors';

import {
    CreateServiceRequestTypeDto,
    ServiceRequestTypeDto,
    UpdateServiceRequestTypeDto,
} from 'features/domain/service-request-type';

import { serviceRequestTypeApi } from './service-request-type.api';
import { serviceRequestTypeKeysFactory } from './service-request-type.keys';

type UpdateServiceRequestTypeEmergencyFlagDto = Pick<
    UpdateServiceRequestTypeDto,
    'emergencyFlag'
>;

const updateCache = (
    queryClient: ReturnType<typeof useQueryClient>,
    serviceRequestType: ServiceRequestTypeDto,
) => {
    queryClient.setQueryData(
        serviceRequestTypeKeysFactory.requestType(serviceRequestType.id),
        serviceRequestType,
    );
    queryClient.invalidateQueries({
        queryKey: serviceRequestTypeKeysFactory.all(),
    });
};

export const useServiceRequestTypeCreateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    ServiceRequestTypeDto,
    CustomAxiosError,
    CreateServiceRequestTypeDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: serviceRequestTypeApi.create,
        onSuccess: (serviceRequestType) => {
            updateCache(queryClient, serviceRequestType);
        },
    });
};

export const useServiceRequestTypeUpdateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    ServiceRequestTypeDto,
    CustomAxiosError,
    UpdateEntity<UpdateServiceRequestTypeDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: serviceRequestTypeApi.update,
        onSuccess: (serviceRequestType) => {
            updateCache(queryClient, serviceRequestType);
        },
    });
};

export const useServiceRequestTypeEmergencyFlagUpdateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    ServiceRequestTypeDto,
    CustomAxiosError,
    UpdateEntity<UpdateServiceRequestTypeEmergencyFlagDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: serviceRequestTypeApi.updateEmergencyFlag,
        onSuccess: (serviceRequestType) => {
            updateCache(queryClient, serviceRequestType);
        },
    });
};

export const useServiceRequestTypeDeleteMutation = (
    meta?: MutationMeta,
): UseMutationResult<void, CustomAxiosError, IdDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: serviceRequestTypeApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.removeQueries({
                queryKey: serviceRequestTypeKeysFactory.requestType(id),
            });

            queryClient.invalidateQueries({
                queryKey: serviceRequestTypeKeysFactory.all(),
            });
        },
    });
};
