import React from 'react';

import { LocationFilteringConfig } from 'features/domain/location';

import { EntityFilter } from 'components/forms';

import { useLocationFilterFormItems } from './useLocationFilterFormItems';

interface LocationsFilterProps {
    filteringConfig?: LocationFilteringConfig;
}

export const LocationsFilter: React.FC<LocationsFilterProps> = ({
    filteringConfig,
}) => {
    const ns = 'location:filter';
    const formItemsProps = useLocationFilterFormItems({ ns });
    return (
        <EntityFilter
            ns={ns}
            filteringConfig={filteringConfig}
            formItemsProps={formItemsProps}
        />
    );
};
