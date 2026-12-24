import React from 'react';

import { StretchedFlex } from 'components/containers';

import { usePagination, useSorting } from 'features/search';

import {
    AttachmentsSortVariant,
    AttachmentsTable,
    useAttachmentFiltering,
} from 'features/domain/attachment';
import { ServiceRequestDto } from 'features/domain/service-request';

import { ServiceRequestAttachmentsTableHeader } from './headers';

interface ServiceRequestAttachmentsTableProps {
    serviceRequest: ServiceRequestDto;
}

export const ServiceRequestAttachmentsTable: React.FC<
    ServiceRequestAttachmentsTableProps
> = ({ serviceRequest }) => {
    const attachmentIds = serviceRequest.units
        .filter((unit) => unit.type === 'ATTACHMENT')
        .map((unit) => unit.id);

    const filteringConfig = useAttachmentFiltering({
        initParams: {
            ids: attachmentIds,
        },
    });
    const paginationConfig = usePagination({
        initPageSize: 100,
    });
    const sortingConfig = useSorting<AttachmentsSortVariant>();

    if (attachmentIds.length === 0) {
        return null;
    }
    return (
        <StretchedFlex vertical byWidth>
            <ServiceRequestAttachmentsTableHeader />
            <AttachmentsTable
                filteringConfig={filteringConfig}
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                showActions={false}
            />
        </StretchedFlex>
    );
};
