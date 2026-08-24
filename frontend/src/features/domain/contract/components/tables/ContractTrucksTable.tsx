import React from 'react';

import { ContractDto } from 'features/domain/contract';
import {
    ForkliftsSortVariant,
    ForkliftsTable,
    useForkliftFiltering,
} from 'features/domain/forklift';
import { useSearch } from 'features/search';

import { StretchedFlex } from 'components/containers';

import { ContractTrucksTableHeader } from './headers';

interface ContractTrucksTableProps {
    contract: ContractDto;
}

export const ContractTrucksTable: React.FC<ContractTrucksTableProps> = ({
    contract,
}) => {
    const filteringConfig = useForkliftFiltering({
        params: {
            contractIds: [contract.id],
        },
    });
    const { paginationConfig, sortingConfig } = useSearch<ForkliftsSortVariant>(
        {
            initPageSize: 5,
            initFromSearchParams: false,
            updateSearchParams: false,
            filteringConfig,
        },
    );

    return (
        <StretchedFlex vertical byWidth>
            <ContractTrucksTableHeader contract={contract} />
            <ForkliftsTable
                filteringConfig={filteringConfig}
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                showActions={false}
            />
        </StretchedFlex>
    );
};
