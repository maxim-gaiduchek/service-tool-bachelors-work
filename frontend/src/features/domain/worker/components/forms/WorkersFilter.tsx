import React from 'react';

import { WorkersSearchParams } from 'features/domain/worker';

import { EntityFilter, EntityFilterProps } from 'components/forms';

import { useWorkerFilterFormItems } from './useWorkerFilterFormItems';

export const WorkersFilter: React.FC<
    Omit<EntityFilterProps<WorkersSearchParams>, 'formItemsProps' | 'ns'>
> = ({ filteringConfig }) => {
    const ns = 'worker:filter';
    const workerFilterFormItems = useWorkerFilterFormItems({ ns });
    return (
        <EntityFilter
            ns={ns}
            filteringConfig={filteringConfig}
            formItemsProps={workerFilterFormItems}
        />
    );
};
