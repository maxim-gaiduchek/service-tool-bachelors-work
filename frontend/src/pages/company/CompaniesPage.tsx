import React from 'react';

import { useTranslation } from 'react-i18next';

import { ScrollableFlex, StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';

import { useSearch } from 'features/search';

import {
    CompaniesFilter,
    CompaniesSortVariant,
    CompaniesTable,
    useCompaniesFiltering,
} from 'features/domain/company';

import { CompaniesPageHeader } from './headers';

export const CompaniesPage: React.FC = () => {
    const filteringConfig = useCompaniesFiltering();
    const { paginationConfig, sortingConfig } = useSearch<CompaniesSortVariant>(
        {
            filteringConfig,
        },
    );

    const { t } = useTranslation('company', { keyPrefix: 'page.root' });

    return (
        <StretchedFlex byWidth byHeight vertical>
            <DocumentTitle path={[t('title')]} />
            <CompaniesPageHeader />
            <ScrollableFlex
                vertical
                style={{
                    height: '100%',
                }}
                gap="large"
            >
                <CompaniesFilter filteringConfig={filteringConfig} />
                <CompaniesTable
                    filteringConfig={filteringConfig}
                    paginationConfig={paginationConfig}
                    sortingConfig={sortingConfig}
                />
            </ScrollableFlex>
        </StretchedFlex>
    );
};
