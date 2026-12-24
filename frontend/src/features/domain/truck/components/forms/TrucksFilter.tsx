import React from 'react';

import { EntityFilter } from 'components/forms';

import {
    TruckFilteringConfig,
    TrucksSearchParams,
} from 'features/domain/truck';

import { useTruckFilterFormItems } from './useTruckFilterFormItems';

interface TrucksFilterProps {
    filteringConfig?: TruckFilteringConfig;
}

interface TrucksFormParams extends Omit<
    TrucksSearchParams,
    'yearOfProductionMin' | 'yearOfProductionMax'
> {
    yearOfProductionRange: [
        TrucksSearchParams['yearOfProductionMin'],
        TrucksSearchParams['yearOfProductionMax'],
    ];
}

export const TrucksFilter: React.FC<
    TrucksFilterProps
> = ({ filteringConfig }) => {
    const ns = 'truck:filter';
    const formItemsProps = useTruckFilterFormItems({ ns });

    const toFormParams = ({
        yearOfProductionMin,
        yearOfProductionMax,
        ...searchParams
    }: TrucksSearchParams): TrucksFormParams => ({
        ...searchParams,
        yearOfProductionRange: [yearOfProductionMin, yearOfProductionMax],
    });

    const toSearchParams = ({
        yearOfProductionRange: [yearOfProductionMin, yearOfProductionMax],
        ...formParams
    }: TrucksFormParams): TrucksSearchParams => ({
        ...formParams,
        yearOfProductionMin,
        yearOfProductionMax,
    });

    return (
        <EntityFilter
            ns={ns}
            filteringConfig={filteringConfig}
            formItemsProps={formItemsProps}
            paramsMapper={{ toFormParams, toSearchParams }}
        />
    );
};
