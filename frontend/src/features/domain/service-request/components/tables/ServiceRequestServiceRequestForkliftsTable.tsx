import React from 'react';

import {
    ForkliftsSortVariant,
    ForkliftsTable,
    useForkliftFiltering,
} from 'features/domain/forklift';
import { ServiceRequestDto } from 'features/domain/service-request';
import { usePagination, useSorting } from 'features/search';

import { StretchedFlex } from 'components/containers';

import { ServiceRequestServiceRequestForkliftsTableHeader } from './headers';

interface ServiceRequestAttachmentsTableProps {
    serviceRequest: ServiceRequestDto;
}

export const ServiceRequestServiceRequestForkliftsTable: React.FC<
    ServiceRequestAttachmentsTableProps
> = ({ serviceRequest }) => {
    const forkliftIds = serviceRequest.units
        .filter((unit) => unit.type === 'FORKLIFT')
        .map((unit) => unit.id);

    const filteringConfig = useForkliftFiltering({
        initParams: {
            ids: forkliftIds,
        },
    });
    const paginationConfig = usePagination({
        initPageSize: 100,
    });
    const sortingConfig = useSorting<ForkliftsSortVariant>();

    if (forkliftIds.length === 0) {
        return null;
    }
    return (
        <StretchedFlex vertical byWidth>
            <ServiceRequestServiceRequestForkliftsTableHeader />
            <ForkliftsTable
                filteringConfig={filteringConfig}
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                showActions={false}
            />
        </StretchedFlex>
    );
};
