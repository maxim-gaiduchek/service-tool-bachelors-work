import { useQuery, type UseQueryResult } from '@tanstack/react-query';
import { UseEntitiesQueryByIds } from 'features/api';
import {
    ForkliftDto,
    ForkliftsPageDto,
    ForkliftsSearchParams,
} from 'features/domain/forklift';
import { CustomAxiosError } from 'features/errors';

import { forkliftApi } from './forklift.api';
import { forkliftKeysFactory } from './forklift.keys';

export const useForkliftQuery = (
    forkliftId: number | undefined,
): UseQueryResult<ForkliftDto, CustomAxiosError> =>
    useQuery({
        queryKey: forkliftKeysFactory.forklift(forkliftId),
        queryFn: () => forkliftApi.get(forkliftId!),
        enabled: !!forkliftId,
    });

export const useForkliftsQuery = (
    params: ForkliftsSearchParams,
    enabled: boolean = true,
): UseQueryResult<ForkliftsPageDto, CustomAxiosError> =>
    useQuery({
        queryKey: forkliftKeysFactory.forklifts(params),
        queryFn: () => forkliftApi.getAll(params),
        enabled,
    });

export const useForkliftsQueryByIds: UseEntitiesQueryByIds<ForkliftDto> = (
    ids,
    enabled,
) => {
    const { data: forkliftsPage, isLoading } = useForkliftsQuery(
        {
            ids,
            pageSize: ids.length,
        },
        enabled,
    );
    return {
        data: forkliftsPage?.forklifts ?? [],
        isLoading,
    };
};
