import {
    type MutationMeta,
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';

import { invalidateQueryKeys } from 'features/api';
import { IdDto, UpdateEntity } from 'features/common';
import { CustomAxiosError } from 'features/errors';

import { historyKeysFactory } from 'features/domain/history';
import { locationKeysFactory } from 'features/domain/location';
import {
    CreateRegionDto,
    RegionDto,
    UpdateRegionDto,
} from 'features/domain/region';
import { serviceRequestKeysFactory } from 'features/domain/service-request';
import { getAllUnitsQueryKeys } from 'features/domain/unit';
import { workerKeysFactory } from 'features/domain/worker';

import { regionApi } from './region.api';
import { regionKeysFactory } from './region.keys';

const getRegionDependentQueryKeys = () => [
    ...getAllUnitsQueryKeys(),
    locationKeysFactory.all(),
    locationKeysFactory.details(),
    workerKeysFactory.all(),
    workerKeysFactory.details(),
    serviceRequestKeysFactory.all(),
    serviceRequestKeysFactory.details(),
];

const updateCache = (
    queryClient: ReturnType<typeof useQueryClient>,
    region: RegionDto,
) => {
    queryClient.setQueryData(regionKeysFactory.region(region.id), region);
    queryClient.invalidateQueries({
        queryKey: regionKeysFactory.all(),
    });
    queryClient.invalidateQueries({
        queryKey: historyKeysFactory.all(),
    });
    invalidateQueryKeys(queryClient, getRegionDependentQueryKeys());
};

export const useRegionCreateMutation = (
    meta?: MutationMeta,
): UseMutationResult<RegionDto, CustomAxiosError, CreateRegionDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: regionApi.create,
        onSuccess: (region) => {
            updateCache(queryClient, region);
        },
    });
};

export const useRegionUpdateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    RegionDto,
    CustomAxiosError,
    UpdateEntity<UpdateRegionDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: regionApi.update,
        onSuccess: (region) => {
            updateCache(queryClient, region);
        },
    });
};

export const useRegionDeleteMutation = (
    meta?: MutationMeta,
): UseMutationResult<void, CustomAxiosError, IdDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: regionApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.removeQueries({
                queryKey: regionKeysFactory.region(id),
            });

            queryClient.invalidateQueries({
                queryKey: regionKeysFactory.all(),
            });
            queryClient.invalidateQueries({
                queryKey: historyKeysFactory.all(),
            });
            invalidateQueryKeys(queryClient, getRegionDependentQueryKeys());
        },
    });
};
