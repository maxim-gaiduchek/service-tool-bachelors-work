import React from 'react';

import { StretchedFlex } from 'components/containers';

import { usePagination, useSorting } from 'features/search';

import {
    AttachmentsSortVariant,
    AttachmentsTable,
    useAttachmentFiltering,
} from 'features/domain/attachment';
import { TruckDto } from 'features/domain/truck';

import { TruckAttachmentsTableHeader } from './headers';

interface TruckAttachmentsTableProps {
    truck: TruckDto;
}

export const TruckAttachmentsTable: React.FC<TruckAttachmentsTableProps> = ({
    truck,
}) => {
    const filteringConfig = useAttachmentFiltering({
        initParams: {
            truckIds: [truck.id],
        },
    });
    const paginationConfig = usePagination({
        initPageSize: 5,
    });
    const sortingConfig = useSorting<AttachmentsSortVariant>();

    return (
        <StretchedFlex vertical byWidth>
            <TruckAttachmentsTableHeader truck={truck} />
            <AttachmentsTable
                filteringConfig={filteringConfig} // TODO data?
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                showTruckSort={false}
            />
        </StretchedFlex>
    );
};
