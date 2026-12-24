import React from 'react';

import { EntityFilter } from 'components/forms';

import {
    ServiceRequestFilteringConfig,
    ServiceRequestsSearchParams,
} from 'features/domain/service-request';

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
    truckIds?: number[];
    attachmentIds?: number[];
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
    const ns = 'serviceRequest:filter';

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
        truckIds: unitIds,
        attachmentIds: unitIds,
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
        truckIds,
        attachmentIds,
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
        unitIds: [...(truckIds ?? []), ...(attachmentIds ?? [])],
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
