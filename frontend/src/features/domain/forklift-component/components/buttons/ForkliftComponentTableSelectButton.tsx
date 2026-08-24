import React from 'react';

import {
    ForkliftComponentDto,
    isForkliftComponentDto,
    useForkliftComponentsQueryByIds,
    useForkliftComponentTableSelectModal,
} from 'features/domain/forklift-component';

import {
    EntityTableSelectButton,
    EntityTableSelectButtonProps,
} from 'components/inputs';

export type ForkliftComponentTableSelectButtonProps = Omit<
    EntityTableSelectButtonProps<ForkliftComponentDto>,
    'isEntity' | 'useEntityTableSelectModal' | 'useEntitiesQueryByIds'
>;

export const ForkliftComponentTableSelectButton: React.FC<
    ForkliftComponentTableSelectButtonProps
> = (props) => (
    <EntityTableSelectButton<ForkliftComponentDto>
        {...props}
        isEntity={isForkliftComponentDto}
        useEntityTableSelectModal={useForkliftComponentTableSelectModal}
        useEntitiesQueryByIds={useForkliftComponentsQueryByIds}
    />
);
