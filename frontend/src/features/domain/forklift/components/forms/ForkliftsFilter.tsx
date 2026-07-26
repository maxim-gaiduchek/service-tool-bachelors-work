import React from 'react';

import {
    ForkliftFilteringConfig,
    ForkliftsSearchParams,
} from 'features/domain/forklift';

import { EntityFilter } from 'components/forms';

import { useForkliftFilterFormItems } from './useForkliftFilterFormItems';

interface ForkliftsFilterProps {
    filteringConfig?: ForkliftFilteringConfig;
}

interface ForkliftsFormParams extends Omit<
    ForkliftsSearchParams,
    'yearOfProductionMin' | 'yearOfProductionMax'
> {
    yearOfProductionRange: [
        ForkliftsSearchParams['yearOfProductionMin'],
        ForkliftsSearchParams['yearOfProductionMax'],
    ];
}

export const ForkliftsFilter: React.FC<
    ForkliftsFilterProps
> = ({ filteringConfig }) => {
    const ns = 'forklift.filter';
    const formItemsProps = useForkliftFilterFormItems({ ns });

    const toFormParams = ({
        yearOfProductionMin,
        yearOfProductionMax,
        ...searchParams
    }: ForkliftsSearchParams): ForkliftsFormParams => ({
        ...searchParams,
        yearOfProductionRange: [yearOfProductionMin, yearOfProductionMax],
    });

    const toSearchParams = ({
        yearOfProductionRange: [yearOfProductionMin, yearOfProductionMax],
        ...formParams
    }: ForkliftsFormParams): ForkliftsSearchParams => ({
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
