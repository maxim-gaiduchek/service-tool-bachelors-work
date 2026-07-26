import React from 'react';

import {
    ForkliftComponentFilteringConfig,
    ForkliftComponentsSearchParams,
} from 'features/domain/forklift-component';

import { EntityFilter } from 'components/forms';

import { useForkliftComponentFilterFormItems } from './useForkliftComponentFilterFormItems';

interface ForkliftComponentsFilterProps {
    filteringConfig?: ForkliftComponentFilteringConfig;
}

interface ForkliftComponentsFormParams extends Omit<
    ForkliftComponentsSearchParams,
    'yearOfProductionMin' | 'yearOfProductionMax'
> {
    yearOfProductionRange: [
        ForkliftComponentsSearchParams['yearOfProductionMin'],
        ForkliftComponentsSearchParams['yearOfProductionMax'],
    ];
}

export const ForkliftComponentsFilter: React.FC<
    ForkliftComponentsFilterProps
> = ({ filteringConfig }) => {
    const ns = 'forkliftComponent.filter';
    const formItemsProps = useForkliftComponentFilterFormItems({ ns });

    const toFormParams = ({
        yearOfProductionMin,
        yearOfProductionMax,
        ...searchParams
    }: ForkliftComponentsSearchParams): ForkliftComponentsFormParams => ({
        ...searchParams,
        yearOfProductionRange: [yearOfProductionMin, yearOfProductionMax],
    });

    const toSearchParams = ({
        yearOfProductionRange: [yearOfProductionMin, yearOfProductionMax],
        ...formParams
    }: ForkliftComponentsFormParams): ForkliftComponentsSearchParams => ({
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
