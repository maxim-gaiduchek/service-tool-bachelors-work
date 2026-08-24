import React from 'react';

import { ForkliftDto } from 'features/domain/forklift';
import {
    ForkliftComponentsSortVariant,
    ForkliftComponentsTable,
    useForkliftComponentFiltering,
} from 'features/domain/forklift-component';
import { usePagination, useSorting } from 'features/search';

import { StretchedFlex } from 'components/containers';

import { ForkliftAttachmentsTableHeader } from './headers';

interface ForkliftAttachmentsTableProps {
    forklift: ForkliftDto;
}

export const ForkliftAttachmentsTable: React.FC<
    ForkliftAttachmentsTableProps
> = ({ forklift }) => {
    const filteringConfig = useForkliftComponentFiltering({
        initParams: {
            forkliftIds: [forklift.id],
        },
    });
    const paginationConfig = usePagination({
        initPageSize: 5,
    });
    const sortingConfig = useSorting<ForkliftComponentsSortVariant>();

    return (
        <StretchedFlex vertical byWidth>
            <ForkliftAttachmentsTableHeader forklift={forklift} />
            <ForkliftComponentsTable
                filteringConfig={filteringConfig} // TODO data?
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                showForkliftSort={false}
            />
        </StretchedFlex>
    );
};
