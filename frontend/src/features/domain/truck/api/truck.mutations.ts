import {
    type MutationMeta,
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';

import { IdDto, UpdateEntity } from 'features/common';
import { CustomAxiosError } from 'features/errors';

import { attachmentKeysFactory } from 'features/domain/attachment';
import { historyKeysFactory } from 'features/domain/history';
import { modelKeysFactory } from 'features/domain/model';
import {
    CreateTruckDto,
    TruckDto,
    UpdateAttachmentsOfTruckDto,
    UpdateTruckDto,
} from 'features/domain/truck';

import { truckApi } from './truck.api';
import { truckKeysFactory } from './truck.keys';

const updateCache = (
    queryClient: ReturnType<typeof useQueryClient>,
    truck: TruckDto,
) => {
    queryClient.setQueryData(truckKeysFactory.truck(truck.id), truck);
    queryClient.invalidateQueries({
        queryKey: truckKeysFactory.all(),
    });
};

export const useTruckCreateMutation = (
    meta?: MutationMeta,
): UseMutationResult<TruckDto, CustomAxiosError, CreateTruckDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: truckApi.create,
        onSuccess: (truck) => {
            updateCache(queryClient, truck);
            queryClient.invalidateQueries({
                queryKey: historyKeysFactory.all(),
            });
            queryClient.invalidateQueries({
                queryKey: modelKeysFactory.all(),
            });
        },
    });
};

export const useTruckUpdateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    TruckDto,
    CustomAxiosError,
    UpdateEntity<UpdateTruckDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: truckApi.update,
        onSuccess: (truck) => {
            updateCache(queryClient, truck);
            queryClient.invalidateQueries({
                queryKey: historyKeysFactory.all(),
            });
            queryClient.invalidateQueries({
                queryKey: modelKeysFactory.all(),
            });
        },
    });
};

export const useTruckDeleteMutation = (
    meta?: MutationMeta,
): UseMutationResult<void, CustomAxiosError, IdDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: truckApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.removeQueries({
                queryKey: truckKeysFactory.truck(id),
            });
            queryClient.invalidateQueries({
                queryKey: truckKeysFactory.all(),
            });
            queryClient.invalidateQueries({
                queryKey: attachmentKeysFactory.all(),
            });
            queryClient.invalidateQueries({
                queryKey: attachmentKeysFactory.details(),
            });
            queryClient.invalidateQueries({
                queryKey: historyKeysFactory.all(),
            });
        },
    });
};

export const useAttachAttachmentsToTruckUpdateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    TruckDto,
    CustomAxiosError,
    UpdateEntity<UpdateAttachmentsOfTruckDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: truckApi.updateComponents,
        onSuccess: (truck) => {
            updateCache(queryClient, truck);
            queryClient.invalidateQueries({
                queryKey: attachmentKeysFactory.all(),
            });
            queryClient.invalidateQueries({
                queryKey: attachmentKeysFactory.details(),
            });
            queryClient.invalidateQueries({
                queryKey: historyKeysFactory.all(),
            });
        },
    });
};
