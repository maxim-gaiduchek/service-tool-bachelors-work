import React from 'react';

import {
    ForkliftDto,
    isForkliftDto,
    useForkliftsQueryByIds,
    useForkliftTableSelectModal,
} from 'features/domain/forklift';

import {
    EntityTableSelectButton,
    EntityTableSelectButtonProps,
} from 'components/inputs';

export type ForkliftTableSelectButtonProps = Omit<
    EntityTableSelectButtonProps<ForkliftDto>,
    'isEntity' | 'useEntityTableSelectModal' | 'useEntitiesQueryByIds'
>;

export const ForkliftTableSelectButton: React.FC<
    ForkliftTableSelectButtonProps
> = (props) => (
    <EntityTableSelectButton<ForkliftDto>
        {...props}
        isEntity={isForkliftDto}
        useEntityTableSelectModal={useForkliftTableSelectModal}
        useEntitiesQueryByIds={useForkliftsQueryByIds}
    />
);
