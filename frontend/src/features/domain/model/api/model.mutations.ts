import {
    type MutationMeta,
    QueryClient,
    useMutation,
    UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';

import { invalidateQueryKeys } from 'features/api';
import { IdDto, UpdateEntity } from 'features/common';
import { CustomAxiosError } from 'features/errors';

import {
    CreateModelDto,
    modelApi,
    ModelDto,
    UpdateModelDto,
} from 'features/domain/model';
import { serviceRequestKeysFactory } from 'features/domain/service-request';
import { getAllUnitsQueryKeys } from 'features/domain/unit';

import { modelKeysFactory } from './model.keys';

const invalidateModelDependentQueries = (queryClient: QueryClient) =>
    invalidateQueryKeys(queryClient, [
        modelKeysFactory.all(),
        ...getAllUnitsQueryKeys(),
        serviceRequestKeysFactory.all(),
        serviceRequestKeysFactory.details(),
    ]);

export const useModelCreateMutation = (
    meta?: MutationMeta,
): UseMutationResult<ModelDto, CustomAxiosError, CreateModelDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: modelApi.create,
        onSuccess: (model) => {
            queryClient.setQueryData(modelKeysFactory.model(model.id), model);
            queryClient.invalidateQueries({
                queryKey: modelKeysFactory.all(),
            });
        },
    });
};

export const useModelUpdateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    ModelDto,
    CustomAxiosError,
    UpdateEntity<UpdateModelDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: modelApi.update,
        onSuccess: (model) => {
            queryClient.setQueryData(modelKeysFactory.model(model.id), model);
            invalidateModelDependentQueries(queryClient);
        },
    });
};

export const useModelDeleteMutation = (
    meta?: MutationMeta,
): UseMutationResult<void, CustomAxiosError, IdDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: modelApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.removeQueries({
                queryKey: modelKeysFactory.model(id),
            });
            invalidateModelDependentQueries(queryClient);
        },
    });
};
