import { useQuery, UseQueryResult } from '@tanstack/react-query';
import {
    manufacturerApi,
    ManufacturerDto,
    ManufacturersSearchParams,
} from 'features/domain/manufacturer';
import { CustomAxiosError } from 'features/errors';

import { manufacturerKeysFactory } from './manufacturer.keys';

export const useManufacturerQuery = (
    manufacturerId: number,
): UseQueryResult<ManufacturerDto, CustomAxiosError> =>
    useQuery({
        queryKey: manufacturerKeysFactory.manufacturer(manufacturerId),
        queryFn: () => manufacturerApi.get(manufacturerId),
    });

export const useManufacturersQuery = (
    params?: ManufacturersSearchParams,
): UseQueryResult<ManufacturerDto[], CustomAxiosError> =>
    useQuery({
        queryKey: manufacturerKeysFactory.manufacturers(params),
        queryFn: () => manufacturerApi.getAll(params),
    });
