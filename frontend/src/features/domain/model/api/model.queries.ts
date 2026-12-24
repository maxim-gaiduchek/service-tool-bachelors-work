import { useQuery, UseQueryResult } from '@tanstack/react-query';

import { CustomAxiosError } from 'features/errors';

import { modelApi, ModelDto, ModelsSearchParams } from 'features/domain/model';

import { modelKeysFactory } from './model.keys';

export const useModelQuery = (
    modelId: number,
): UseQueryResult<ModelDto, CustomAxiosError> =>
    useQuery({
        queryKey: modelKeysFactory.model(modelId),
        placeholderData: undefined,
        queryFn: () => modelApi.get(modelId),
    });

export const useModelsQuery = (
    params?: ModelsSearchParams,
    enabled = true,
): UseQueryResult<ModelDto[], CustomAxiosError> =>
    useQuery({
        queryKey: modelKeysFactory.models(params),
        queryFn: () => modelApi.getAll(params),
        enabled,
    });
