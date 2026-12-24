import { useQuery, type UseQueryResult } from '@tanstack/react-query';

import { CustomAxiosError } from 'features/errors';

import {
    LocationDto,
    LocationsPageDto,
    LocationsSearchParams,
} from 'features/domain/location';

import { locationApi } from './location.api';
import { locationKeysFactory } from './location.keys';

export const useLocationQuery = (
    locationId: number | undefined,
): UseQueryResult<LocationDto, CustomAxiosError> =>
    useQuery({
        queryKey: locationKeysFactory.location(locationId),
        placeholderData: undefined,
        queryFn: () => locationApi.get(locationId!),
        enabled: !!locationId,
    });

export const useLocationsQuery = (
    params: LocationsSearchParams,
    enabled = true,
    refetchOnMount?: boolean | 'always',
): UseQueryResult<LocationsPageDto, CustomAxiosError> =>
    useQuery({
        queryKey: locationKeysFactory.locations(params),
        queryFn: () => locationApi.getAll(params),
        enabled,
        refetchOnMount,
    });

export const useLocationsRequest =
    () => async (params: LocationsSearchParams) =>
        locationApi.request(params);
