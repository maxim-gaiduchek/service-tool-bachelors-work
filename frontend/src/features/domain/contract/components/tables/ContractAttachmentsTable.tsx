import React from 'react';

import { ContractDto } from 'features/domain/contract';
import {
    ForkliftComponentsSortVariant,
    ForkliftComponentsTable,
    useForkliftComponentFiltering,
} from 'features/domain/forklift-component';
import { useSearch } from 'features/search';

import { StretchedFlex } from 'components/containers';

import { ContractAttachmentsTableHeader } from './headers';

interface ContractAttachmentsTableProps {
    contract: ContractDto;
}

export const ContractAttachmentsTable: React.FC<
    ContractAttachmentsTableProps
> = ({ contract }) => {
    const filteringConfig = useForkliftComponentFiltering({
        params: {
            contractIds: [contract.id],
        },
    });
    const { paginationConfig, sortingConfig } =
        useSearch<ForkliftComponentsSortVariant>({
            initPageSize: 5,
            initFromSearchParams: false,
            updateSearchParams: false,
            filteringConfig,
        });

    return (
        <StretchedFlex vertical byWidth>
            <ContractAttachmentsTableHeader contract={contract} />
            <ForkliftComponentsTable
                filteringConfig={filteringConfig}
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                showActions={false}
            />
        </StretchedFlex>
    );
};
