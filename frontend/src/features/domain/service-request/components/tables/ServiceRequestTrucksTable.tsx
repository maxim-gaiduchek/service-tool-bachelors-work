import React from 'react';

import { StretchedFlex } from 'components/containers';

import { usePagination, useSorting } from 'features/search';

import { ServiceRequestDto } from 'features/domain/service-request';
import {
    TrucksSortVariant,
    TrucksTable,
    useTruckFiltering,
} from 'features/domain/truck';

import { ServiceRequestTrucksTableHeader } from './headers';

interface ServiceRequestAttachmentsTableProps {
    serviceRequest: ServiceRequestDto;
}

export const ServiceRequestTrucksTable: React.FC<
    ServiceRequestAttachmentsTableProps
> = ({ serviceRequest }) => {
    const truckIds = serviceRequest.units
        .filter((unit) => unit.type === 'TRUCK')
        .map((unit) => unit.id);

    const filteringConfig = useTruckFiltering({
        initParams: {
            ids: truckIds,
        },
    });
    const paginationConfig = usePagination({
        initPageSize: 100,
    });
    const sortingConfig = useSorting<TrucksSortVariant>();

    if (truckIds.length === 0) {
        return null;
    }
    return (
        <StretchedFlex vertical byWidth>
            <ServiceRequestTrucksTableHeader />
            <TrucksTable
                filteringConfig={filteringConfig}
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                showActions={false}
            />
        </StretchedFlex>
    );
};
