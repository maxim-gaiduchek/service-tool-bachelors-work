import { useQuery, type UseQueryResult } from '@tanstack/react-query';

import { CustomAxiosError } from 'features/errors';

import { RegionDto } from 'features/domain/region';

import { regionApi } from './region.api';
import { regionKeysFactory } from './region.keys';

export const useRegionQuery = (
    regionId: number | undefined,
): UseQueryResult<RegionDto, CustomAxiosError> =>
    useQuery({
        queryKey: regionKeysFactory.region(regionId),
        placeholderData: undefined,
        queryFn: () => regionApi.get(regionId!),
        enabled: !!regionId,
    });

export const useRegionsQuery = (): UseQueryResult<
    RegionDto[],
    CustomAxiosError
> =>
    useQuery({
        queryKey: regionKeysFactory.all(),
        queryFn: regionApi.getAll,
    });
