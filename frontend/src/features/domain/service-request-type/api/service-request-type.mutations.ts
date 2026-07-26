import {
    useMutation,
    UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';
import { IdDto, UpdateEntity } from 'features/common';
import {
    CreateServiceRequestTypeDto,
    ServiceRequestTypeDto,
    UpdateServiceRequestTypeDto,
} from 'features/domain/service-request-type';
import { CustomAxiosError } from 'features/errors';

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

export const useServiceRequestTypeCreateMutation = (): UseMutationResult<
    ServiceRequestTypeDto,
    CustomAxiosError,
    CreateServiceRequestTypeDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: serviceRequestTypeApi.create,
        onSuccess: (serviceRequestType) => {
            updateCache(queryClient, serviceRequestType);
        },
    });
};

export const useServiceRequestTypeUpdateMutation = (): UseMutationResult<
    ServiceRequestTypeDto,
    CustomAxiosError,
    UpdateEntity<UpdateServiceRequestTypeDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: serviceRequestTypeApi.update,
        onSuccess: (serviceRequestType) => {
            updateCache(queryClient, serviceRequestType);
        },
    });
};

export const useServiceRequestTypeEmergencyFlagUpdateMutation =
    (): UseMutationResult<
        ServiceRequestTypeDto,
        CustomAxiosError,
        UpdateEntity<UpdateServiceRequestTypeEmergencyFlagDto>
    > => {
        const queryClient = useQueryClient();
        return useMutation({
            mutationFn: serviceRequestTypeApi.updateEmergencyFlag,
            onSuccess: (serviceRequestType) => {
                updateCache(queryClient, serviceRequestType);
            },
        });
    };

export const useServiceRequestTypeDeleteMutation = (): UseMutationResult<
    void,
    CustomAxiosError,
    IdDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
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
