import { useQuery, type UseQueryResult } from '@tanstack/react-query';
import { UseEntitiesQueryByIds } from 'features/api';
import {
    ForkliftComponentDto,
    ForkliftComponentsPageDto,
    ForkliftComponentsSearchParams,
} from 'features/domain/forklift-component';
import { CustomAxiosError } from 'features/errors';

import { forkliftComponentApi } from './forklift-component.api';
import { forkliftComponentKeysFactory } from './forklift-component.keys';

export const useForkliftComponentQuery = (
    forkliftComponentId: number | undefined,
): UseQueryResult<ForkliftComponentDto, CustomAxiosError> =>
    useQuery({
        queryKey:
            forkliftComponentKeysFactory.forkliftComponent(forkliftComponentId),
        queryFn: () => forkliftComponentApi.get(forkliftComponentId!),
        enabled: !!forkliftComponentId,
    });

export const useForkliftComponentsQuery = (
    params: ForkliftComponentsSearchParams,
    enabled: boolean = true,
): UseQueryResult<ForkliftComponentsPageDto, CustomAxiosError> =>
    useQuery({
        queryKey: forkliftComponentKeysFactory.forkliftComponents(params),
        queryFn: () => forkliftComponentApi.getAll(params),
        enabled,
    });

export const useForkliftComponentsQueryByIds: UseEntitiesQueryByIds<
    ForkliftComponentDto
> = (ids, enabled) => {
    const { data: forkliftComponentsPage, isLoading } =
        useForkliftComponentsQuery(
            {
                ids,
                pageSize: ids.length,
            },
            enabled,
        );
    return {
        data: forkliftComponentsPage?.forkliftComponents ?? [],
        isLoading,
    };
};
