import React from 'react';

import {
    EntityTableSelectButton,
    EntityTableSelectButtonProps,
} from 'components/inputs';

import {
    isTruckDto,
    TruckDto,
    useTrucksQueryByIds,
    useTruckTableSelectModal,
} from 'features/domain/truck';

export type TruckTableSelectButtonProps = Omit<
    EntityTableSelectButtonProps<TruckDto>,
    'isEntity' | 'useEntityTableSelectModal' | 'useEntitiesQueryByIds'
>;

export const TruckTableSelectButton: React.FC<TruckTableSelectButtonProps> = (
    props,
) => (
    <EntityTableSelectButton<TruckDto>
        {...props}
        isEntity={isTruckDto}
        useEntityTableSelectModal={useTruckTableSelectModal}
        useEntitiesQueryByIds={useTrucksQueryByIds}
    />
);
