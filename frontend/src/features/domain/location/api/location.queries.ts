import { useQuery, type UseQueryResult } from '@tanstack/react-query';
import {
    LocationDto,
    LocationsPageDto,
    LocationsSearchParams,
} from 'features/domain/location';
import { CustomAxiosError } from 'features/errors';

import { locationApi } from './location.api';
import { locationKeysFactory } from './location.keys';

export const useLocationQuery = (
    locationId: number | undefined,
): UseQueryResult<LocationDto, CustomAxiosError> =>
    useQuery({
        queryKey: locationKeysFactory.location(locationId),
        queryFn: () => locationApi.get(locationId!),
        enabled: !!locationId,
    });

export const useLocationsQuery = (
    params: LocationsSearchParams,
    enabled = true,
): UseQueryResult<LocationsPageDto, CustomAxiosError> =>
    useQuery({
        queryKey: locationKeysFactory.locations(params),
        queryFn: () => locationApi.getAll(params),
        enabled,
    });

export const useLocationsRequest =
    () => async (params: LocationsSearchParams) =>
        locationApi.request(params);
