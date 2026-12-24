import React from 'react';

import { StretchedFlex } from 'components/containers';

import { useSearch } from 'features/search';

import { ContractDto } from 'features/domain/contract';
import {
    TrucksSortVariant,
    TrucksTable,
    useTruckFiltering,
} from 'features/domain/truck';

import { ContractTrucksTableHeader } from './headers';

interface ContractTrucksTableProps {
    contract: ContractDto;
}

export const ContractTrucksTable: React.FC<ContractTrucksTableProps> = ({
    contract,
}) => {
    const filteringConfig = useTruckFiltering({
        params: {
            contractIds: [contract.id],
        },
    });
    const { paginationConfig, sortingConfig } = useSearch<TrucksSortVariant>({
        initPageSize: 5,
        initFromSearchParams: false,
        updateSearchParams: false,
        filteringConfig,
    });

    return (
        <StretchedFlex vertical byWidth>
            <ContractTrucksTableHeader contract={contract} />
            <TrucksTable
                filteringConfig={filteringConfig}
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                showActions={false}
            />
        </StretchedFlex>
    );
};
