import React from 'react';

import { useTranslation } from 'react-i18next';

import { ScrollableFlex, StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';

import { useSearch } from 'features/search';

import {
    ContractFilter,
    ContractsSortVariant,
    ContractsTable,
    useContractFiltering,
} from 'features/domain/contract';

import { ContractsPageHeader } from './headers';

export const ContractsPage: React.FC = () => {
    const filteringConfig = useContractFiltering();
    const { paginationConfig, sortingConfig } = useSearch<ContractsSortVariant>(
        {
            filteringConfig,
        },
    );

    const { t } = useTranslation('contract', { keyPrefix: 'page.root' });

    return (
        <StretchedFlex byWidth byHeight vertical>
            <DocumentTitle path={[t('title')]} />
            <ContractsPageHeader />
            <ScrollableFlex
                vertical
                style={{
                    height: '100%',
                }}
                gap="large"
            >
                <ContractFilter filteringConfig={filteringConfig} />
                <ContractsTable
                    filteringConfig={filteringConfig}
                    paginationConfig={paginationConfig}
                    sortingConfig={sortingConfig}
                />
            </ScrollableFlex>
        </StretchedFlex>
    );
};
