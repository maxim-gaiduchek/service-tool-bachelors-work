import React from 'react';

import {
    CompaniesFilter,
    CompaniesSortVariant,
    CompaniesTable,
    useCompaniesFiltering,
} from 'features/domain/company';
import { useSearch } from 'features/search';
import { useTranslation } from 'react-i18next';

import { ScrollableFlex, StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';

import { CompaniesPageHeader } from './headers';

export const CompaniesPage: React.FC = () => {
    const filteringConfig = useCompaniesFiltering();
    const { paginationConfig, sortingConfig } = useSearch<CompaniesSortVariant>(
        {
            filteringConfig,
        },
    );

    const { t } = useTranslation();
    const ns = 'company.page.root';

    return (
        <StretchedFlex vertical byWidth gap="large" style={{ padding: 24 }}>
            <DocumentTitle path={[t(`${ns}.title`)]} />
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
