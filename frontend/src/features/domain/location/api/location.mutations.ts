import {
    type MutationMeta,
    useMutation,
    type UseMutationResult,
    useQueryClient,
} from '@tanstack/react-query';

import { invalidateQueryKeys } from 'features/api';
import { IdDto, UpdateEntity } from 'features/common';
import { CustomAxiosError } from 'features/errors';

import { contactPersonKeysFactory } from 'features/domain/contact-person';
import { historyKeysFactory } from 'features/domain/history';
import {
    CreateLocationDto,
    LocationDto,
    UpdateLocationDto,
} from 'features/domain/location';
import { serviceRequestKeysFactory } from 'features/domain/service-request';
import { getAllUnitsQueryKeys } from 'features/domain/unit';

import { locationApi } from './location.api';
import { locationKeysFactory } from './location.keys';

const getLocationDependentQueryKeys = () => [
    ...getAllUnitsQueryKeys(),
    contactPersonKeysFactory.all(),
    contactPersonKeysFactory.details(),
    serviceRequestKeysFactory.all(),
    serviceRequestKeysFactory.details(),
];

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
    queryClient.invalidateQueries({
        queryKey: historyKeysFactory.all(),
    });
    invalidateQueryKeys(queryClient, getLocationDependentQueryKeys());
};

export const useLocationCreateMutation = (
    meta?: MutationMeta,
): UseMutationResult<LocationDto, CustomAxiosError, CreateLocationDto> => {
    const queryClient = useQueryClient();

    return useMutation({
        meta,
        mutationFn: locationApi.create,
        onSuccess: (location) => {
            updateCache(queryClient, location);
        },
    });
};

export const useLocationUpdateMutation = (
    meta?: MutationMeta,
): UseMutationResult<
    LocationDto,
    CustomAxiosError,
    UpdateEntity<UpdateLocationDto>
> => {
    const queryClient = useQueryClient();

    return useMutation({
        meta,
        mutationFn: locationApi.update,
        onSuccess: (location) => {
            updateCache(queryClient, location);
        },
    });
};

export const useLocationDeleteMutation = (
    meta?: MutationMeta,
): UseMutationResult<void, CustomAxiosError, IdDto> => {
    const queryClient = useQueryClient();
    return useMutation({
        meta,
        mutationFn: locationApi.delete,
        onSuccess: (_, { id }) => {
            queryClient.removeQueries({
                queryKey: locationKeysFactory.location(id),
            });
            queryClient.invalidateQueries({
                queryKey: locationKeysFactory.all(),
            });
            queryClient.invalidateQueries({
                queryKey: historyKeysFactory.all(),
            });
            invalidateQueryKeys(queryClient, getLocationDependentQueryKeys());
        },
    });
};
