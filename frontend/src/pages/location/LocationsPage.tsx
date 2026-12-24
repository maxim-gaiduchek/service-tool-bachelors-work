import React from 'react';

import { useTranslation } from 'react-i18next';

import { ScrollableFlex, StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';

import { useSearch } from 'features/search';

import {
    LocationsFilter,
    LocationsSortVariant,
    LocationsTable,
    useLocationFiltering,
} from 'features/domain/location';

import { LocationsPageHeader } from './headers';

export const LocationsPage: React.FC = () => {
    const filteringConfig = useLocationFiltering();
    const { paginationConfig, sortingConfig } = useSearch<LocationsSortVariant>(
        {
            filteringConfig,
        },
    );

    const { t } = useTranslation('location', { keyPrefix: 'page.root' });

    return (
        <StretchedFlex byWidth byHeight vertical>
            <DocumentTitle path={[t('title')]} />
            <LocationsPageHeader />
            <ScrollableFlex
                vertical
                style={{
                    height: '100%',
                }}
                gap="large"
            >
                <LocationsFilter filteringConfig={filteringConfig} />
                <LocationsTable
                    filteringConfig={filteringConfig}
                    paginationConfig={paginationConfig}
                    sortingConfig={sortingConfig}
                />
            </ScrollableFlex>
        </StretchedFlex>
    );
};
