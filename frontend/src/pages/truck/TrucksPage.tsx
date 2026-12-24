import React from 'react';

import { useTranslation } from 'react-i18next';

import { ScrollableFlex, StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';
import { TrucksPageHeader } from 'pages/truck/headers';

import { useSearch } from 'features/search';

import {
    TrucksFilter,
    TrucksSortVariant,
    TrucksTable,
    useTruckFiltering,
} from 'features/domain/truck';

export const TrucksPage: React.FC = () => {
    const filteringConfig = useTruckFiltering();
    const { paginationConfig, sortingConfig } = useSearch<TrucksSortVariant>({
        filteringConfig,
    });

    const { t } = useTranslation('truck', { keyPrefix: 'page.root' });

    return (
        <StretchedFlex byWidth byHeight vertical>
            <DocumentTitle path={[t('title')]} />
            <TrucksPageHeader />
            <ScrollableFlex
                vertical
                style={{
                    height: '100%',
                }}
                gap="large"
            >
                <TrucksFilter filteringConfig={filteringConfig} />
                <TrucksTable
                    filteringConfig={filteringConfig}
                    paginationConfig={paginationConfig}
                    sortingConfig={sortingConfig}
                />
            </ScrollableFlex>
        </StretchedFlex>
    );
};
