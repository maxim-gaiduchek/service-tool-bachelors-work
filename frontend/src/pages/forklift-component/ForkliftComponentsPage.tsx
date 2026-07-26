import React from 'react';

import {
    ForkliftComponentsFilter,
    ForkliftComponentsSortVariant,
    ForkliftComponentsTable,
    useForkliftComponentFiltering,
} from 'features/domain/forklift-component';
import { useSearch } from 'features/search';
import { useTranslation } from 'react-i18next';

import { ScrollableFlex, StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';

import { ForkliftComponentsPageHeader } from './headers';

export const ForkliftComponentsPage: React.FC = () => {
    const filteringConfig = useForkliftComponentFiltering();
    const { paginationConfig, sortingConfig } =
        useSearch<ForkliftComponentsSortVariant>({
            filteringConfig,
        });

    const { t } = useTranslation();
    const ns = 'forkliftComponent.page.root';

    return (
        <StretchedFlex vertical byWidth gap="large" style={{ padding: 24 }}>
            <DocumentTitle path={[t(`${ns}.title`)]} />
            <ForkliftComponentsPageHeader />
            <ScrollableFlex
                vertical
                style={{
                    height: '100%',
                }}
                gap="large"
            >
                <ForkliftComponentsFilter filteringConfig={filteringConfig} />
                <ForkliftComponentsTable
                    filteringConfig={filteringConfig}
                    paginationConfig={paginationConfig}
                    sortingConfig={sortingConfig}
                />
            </ScrollableFlex>
        </StretchedFlex>
    );
};
