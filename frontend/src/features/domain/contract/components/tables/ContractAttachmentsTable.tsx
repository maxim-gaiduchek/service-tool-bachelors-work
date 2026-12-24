import React from 'react';

import { StretchedFlex } from 'components/containers';

import { useSearch } from 'features/search';

import {
    AttachmentsSortVariant,
    AttachmentsTable,
    useAttachmentFiltering,
} from 'features/domain/attachment';
import { ContractDto } from 'features/domain/contract';

import { ContractAttachmentsTableHeader } from './headers';

interface ContractAttachmentsTableProps {
    contract: ContractDto;
}

export const ContractAttachmentsTable: React.FC<
    ContractAttachmentsTableProps
> = ({ contract }) => {
    const filteringConfig = useAttachmentFiltering({
        params: {
            contractIds: [contract.id],
        },
    });
    const { paginationConfig, sortingConfig } =
        useSearch<AttachmentsSortVariant>({
            initPageSize: 5,
            initFromSearchParams: false,
            updateSearchParams: false,
            filteringConfig,
        });

    return (
        <StretchedFlex vertical byWidth>
            <ContractAttachmentsTableHeader contract={contract} />
            <AttachmentsTable
                filteringConfig={filteringConfig}
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                showActions={false}
            />
        </StretchedFlex>
    );
};
