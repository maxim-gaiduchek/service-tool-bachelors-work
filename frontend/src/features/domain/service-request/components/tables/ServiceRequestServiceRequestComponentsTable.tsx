import React from 'react';

import {
    ForkliftComponentsSortVariant,
    ForkliftComponentsTable,
    useForkliftComponentFiltering,
} from 'features/domain/forklift-component';
import { ServiceRequestDto } from 'features/domain/service-request';
import { usePagination, useSorting } from 'features/search';

import { StretchedFlex } from 'components/containers';

import { ServiceRequestServiceRequestComponentsTableHeader } from './headers';

interface ServiceRequestAttachmentsTableProps {
    serviceRequest: ServiceRequestDto;
}

export const ServiceRequestServiceRequestComponentsTable: React.FC<
    ServiceRequestAttachmentsTableProps
> = ({ serviceRequest }) => {
    const forkliftComponentIds = serviceRequest.units
        .filter((unit) => unit.type === 'FORKLIFT_COMPONENT')
        .map((unit) => unit.id);

    const filteringConfig = useForkliftComponentFiltering({
        initParams: {
            ids: forkliftComponentIds,
        },
    });
    const paginationConfig = usePagination({
        initPageSize: 100,
    });
    const sortingConfig = useSorting<ForkliftComponentsSortVariant>();

    if (forkliftComponentIds.length === 0) {
        return null;
    }
    return (
        <StretchedFlex vertical byWidth>
            <ServiceRequestServiceRequestComponentsTableHeader />
            <ForkliftComponentsTable
                filteringConfig={filteringConfig}
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                showActions={false}
            />
        </StretchedFlex>
    );
};
