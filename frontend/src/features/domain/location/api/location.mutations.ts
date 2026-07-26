import {
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';

import { IdDto, UpdateEntity } from 'features/common';
import {
    CreateLocationDto,
    LocationDto,
    UpdateLocationDto,
} from 'features/domain/location';
import { CustomAxiosError } from 'features/errors';

import { locationApi } from './location.api';
import { locationKeysFactory } from './location.keys';

const updateCache = (
    queryClient: ReturnType<typeof useQueryClient>,
    location: LocationDto,
) => {
    queryClient.setQueryData(
        locationKeysFactory.location(location.id),
        location,
    );
    queryClient.invalidateQueries({
        queryKey: locationKeysFactory.all(),
    });
};

export const useLocationCreateMutation = (): UseMutationResult<
    LocationDto,
    CustomAxiosError,
    CreateLocationDto
> => {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: locationApi.create,
        onSuccess: (location) => {
            updateCache(queryClient, location);
        },
    });
};

export const useLocationUpdateMutation = (): UseMutationResult<
    LocationDto,
    CustomAxiosError,
    UpdateEntity<UpdateLocationDto>
> => {
    const queryClient = useQueryClient();

    return useMutation({
        mutationFn: locationApi.update,
        onSuccess: (location) => {
            updateCache(queryClient, location);
        },
    });
};

export const useLocationDeleteMutation = (): UseMutationResult<
    void,
    CustomAxiosError,
    IdDto
> => {
    const queryClient = useQueryClient();
    return useMutation({
        mutationFn: locationApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.removeQueries({
                queryKey: locationKeysFactory.location(id),
            });
            queryClient.invalidateQueries({
                queryKey: locationKeysFactory.all(),
            });
        },
    });
};
