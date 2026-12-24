import React, { useCallback, useState } from 'react';

import { IdDto } from 'features/common';

import { areEntitiesEqual } from './funcs';

interface UseSelectedEntitiesResult<TEntity extends IdDto> {
    selectedEntities: TEntity[];
    setSelectedEntities: React.Dispatch<React.SetStateAction<TEntity[]>>;
    replaceSelectedEntities: (entities: TEntity[]) => void;
}

export const useSelectedEntities = <TEntity extends IdDto>(
    values: TEntity[],
): UseSelectedEntitiesResult<TEntity> => {
    const [selectedEntities, setSelectedEntities] = useState<TEntity[]>(values);
    const [syncedValues, setSyncedValues] = useState<TEntity[]>(values);

    if (!areEntitiesEqual(syncedValues, values)) {
        setSyncedValues(values);
        setSelectedEntities(values);
    }

    const replaceSelectedEntities = useCallback((entities: TEntity[]) => {
        setSelectedEntities((prev) =>
            areEntitiesEqual(prev, entities) ? prev : entities,
        );
    }, []);

    return {
        selectedEntities,
        setSelectedEntities,
        replaceSelectedEntities,
    };
};
