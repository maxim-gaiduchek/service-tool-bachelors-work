import { useQuery, type UseQueryResult } from '@tanstack/react-query';

import { UseEntitiesQueryByIds } from 'features/api';
import { CustomAxiosError } from 'features/errors';

import {
    TruckDto,
    TrucksPageDto,
    TrucksSearchParams,
} from 'features/domain/truck';

import { truckApi } from './truck.api';
import { truckKeysFactory } from './truck.keys';

export const useTruckQuery = (
    truckId: number | undefined,
): UseQueryResult<TruckDto, CustomAxiosError> =>
    useQuery({
        queryKey: truckKeysFactory.truck(truckId),
        placeholderData: undefined,
        queryFn: () => truckApi.get(truckId!),
        enabled: !!truckId,
    });

export const useTrucksQuery = (
    params: TrucksSearchParams,
    enabled = true,
    refetchOnMount?: boolean | 'always',
): UseQueryResult<TrucksPageDto, CustomAxiosError> =>
    useQuery({
        queryKey: truckKeysFactory.trucks(params),
        queryFn: () => truckApi.getAll(params),
        enabled,
        refetchOnMount,
    });

export const useTrucksQueryByIds: UseEntitiesQueryByIds<TruckDto> = (
    ids,
    enabled,
) => {
    const { data: trucksPage, isLoading } = useTrucksQuery(
        {
            ids,
            pageSize: ids.length,
        },
        enabled,
    );
    return {
        data: trucksPage?.trucks ?? [],
        isLoading,
    };
};
