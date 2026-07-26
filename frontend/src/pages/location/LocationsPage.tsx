import React from 'react';

import {
    LocationsFilter,
    LocationsSortVariant,
    LocationsTable,
    useLocationFiltering,
} from 'features/domain/location';
import { useSearch } from 'features/search';
import { useTranslation } from 'react-i18next';

import { ScrollableFlex, StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';

import { LocationsPageHeader } from './headers';

export const LocationsPage: React.FC = () => {
    const filteringConfig = useLocationFiltering();
    const { paginationConfig, sortingConfig } = useSearch<LocationsSortVariant>(
        {
            filteringConfig,
        },
    );

    const { t } = useTranslation();
    const ns = 'location.page.root';

    return (
        <StretchedFlex vertical byWidth gap="large" style={{ padding: 24 }}>
            <DocumentTitle path={[t(`${ns}.title`)]} />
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
