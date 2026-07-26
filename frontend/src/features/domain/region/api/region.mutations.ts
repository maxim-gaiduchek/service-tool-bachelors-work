import {
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';
import { IdDto, UpdateEntity } from 'features/common';
import {
    CreateRegionDto,
    RegionDto,
    UpdateRegionDto,
} from 'features/domain/region';
import { CustomAxiosError } from 'features/errors';

import { regionApi } from './region.api';
import { regionKeysFactory } from './region.keys';

const updateCache = (
    queryClient: ReturnType<typeof useQueryClient>,
    region: RegionDto,
) => {
    queryClient.setQueryData(regionKeysFactory.region(region.id), region);
    queryClient.invalidateQueries({
        queryKey: regionKeysFactory.all(),
    });
};

export const useRegionCreateMutation = (): UseMutationResult<
    RegionDto,
    CustomAxiosError,
    CreateRegionDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: regionApi.create,
        onSuccess: (region) => {
            updateCache(queryClient, region);
        },
    });
};

export const useRegionUpdateMutation = (): UseMutationResult<
    RegionDto,
    CustomAxiosError,
    UpdateEntity<UpdateRegionDto>
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: regionApi.update,
        onSuccess: (region) => {
            updateCache(queryClient, region);
        },
    });
};

export const useRegionDeleteMutation = (): UseMutationResult<
    void,
    CustomAxiosError,
    IdDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: regionApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.removeQueries({
                queryKey: regionKeysFactory.region(id),
            });

            queryClient.invalidateQueries({
                queryKey: regionKeysFactory.all(),
            });
        },
    });
};
