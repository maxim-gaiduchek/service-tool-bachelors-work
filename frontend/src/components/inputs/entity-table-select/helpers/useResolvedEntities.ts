import { useMemo } from 'react';

import { UseEntitiesQueryByIds } from 'features/api';
import { IdDto } from 'features/common';

import { extractEntitiesFromValue, extractIdsFromValue } from './funcs';
import {
    EMPTY_ENTITIES,
    EntityTableSelectValue,
} from './types';

interface UseResolvedEntitiesProps<TEntity extends IdDto> {
    value: EntityTableSelectValue<TEntity>;
    multiple: boolean;
    isEntity: (value: unknown) => value is TEntity;
    useEntitiesQueryByIds?: UseEntitiesQueryByIds<TEntity>;
}

interface UseResolvedEntitiesResult<TEntity extends IdDto> {
    entities: TEntity[];
    loading: boolean;
}

export const useResolvedEntities = <TEntity extends IdDto>({
    value,
    multiple,
    isEntity,
    useEntitiesQueryByIds,
}: UseResolvedEntitiesProps<TEntity>): UseResolvedEntitiesResult<TEntity> => {
    const directEntities = useMemo(
        () => extractEntitiesFromValue(value, multiple, isEntity),
        [value, multiple, isEntity],
    );

    const idsFromValue = useMemo(
        () => extractIdsFromValue(value, multiple),
        [value, multiple],
    );

    const shouldHydrate =
        directEntities.length === 0 && idsFromValue.length > 0;

    const queryResult = useEntitiesQueryByIds?.(idsFromValue, shouldHydrate);

    const hydratedEntities = useMemo(
        () => queryResult?.data ?? (EMPTY_ENTITIES as TEntity[]),
        [queryResult?.data],
    );

    const entities = useMemo(() => {
        if (directEntities.length > 0) {
            return directEntities;
        }

        if (shouldHydrate) {
            return hydratedEntities;
        }

        return EMPTY_ENTITIES as TEntity[];
    }, [directEntities, hydratedEntities, shouldHydrate]);

    return {
        entities,
        loading: queryResult?.isLoading ?? false,
    };
};
