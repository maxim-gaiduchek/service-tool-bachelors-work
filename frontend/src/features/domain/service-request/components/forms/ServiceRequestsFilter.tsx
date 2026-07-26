import React from 'react';

import {
    ServiceRequestFilteringConfig,
    ServiceRequestsSearchParams,
} from 'features/domain/service-request';

import { EntityFilter } from 'components/forms';

import { useServiceRequestFilterFormItems } from './useServiceRequestFilterFormItems';

interface ServiceRequestsFilterProps {
    filteringConfig?: ServiceRequestFilteringConfig;
}

interface ServiceRequestsFormParams extends Omit<
    ServiceRequestsSearchParams,
    | 'preferredExecutionDateMin'
    | 'preferredExecutionDateMax'
    | 'preferredExecutionTimeMin'
    | 'preferredExecutionTimeMax'
> {
    forkliftIds?: number[];
    forkliftComponentIds?: number[];
    preferredExecutionDateRange: [
        ServiceRequestsSearchParams['preferredExecutionDateMin'],
        ServiceRequestsSearchParams['preferredExecutionDateMax'],
    ];
    preferredExecutionTimeRange: [
        ServiceRequestsSearchParams['preferredExecutionTimeMin'],
        ServiceRequestsSearchParams['preferredExecutionTimeMax'],
    ];
}

export const ServiceRequestsFilter: React.FC<ServiceRequestsFilterProps> = ({
    filteringConfig,
}) => {
    const ns = 'serviceRequest.filter';

    const formItemsProps = useServiceRequestFilterFormItems({ ns });

    const toFormParams = ({
        unitIds,
        preferredExecutionDateMin,
        preferredExecutionDateMax,
        preferredExecutionTimeMin,
        preferredExecutionTimeMax,
        ...searchParams
    }: ServiceRequestsSearchParams): ServiceRequestsFormParams => ({
        ...searchParams,
        forkliftIds: unitIds,
        forkliftComponentIds: unitIds,
        preferredExecutionDateRange: [
            preferredExecutionDateMin,
            preferredExecutionDateMax,
        ],
        preferredExecutionTimeRange: [
            preferredExecutionTimeMin,
            preferredExecutionTimeMax,
        ],
    });

    const toSearchParams = ({
        forkliftIds,
        forkliftComponentIds,
        preferredExecutionDateRange: [
            preferredExecutionDateMin,
            preferredExecutionDateMax,
        ],
        preferredExecutionTimeRange: [
            preferredExecutionTimeMin,
            preferredExecutionTimeMax,
        ],
        ...formParams
    }: ServiceRequestsFormParams): ServiceRequestsSearchParams => ({
        ...formParams,
        unitIds: [...(forkliftIds ?? []), ...(forkliftComponentIds ?? [])],
        preferredExecutionDateMin,
        preferredExecutionDateMax,
        preferredExecutionTimeMin,
        preferredExecutionTimeMax,
    });

    return (
        <EntityFilter
            ns={ns}
            filteringConfig={filteringConfig}
            formItemsProps={formItemsProps}
            paramsMapper={{
                toFormParams,
                toSearchParams,
            }}
        />
    );
};
