import React from 'react';

import {
    ForkliftsFilter,
    ForkliftsSortVariant,
    ForkliftsTable,
    useForkliftFiltering,
} from 'features/domain/forklift';
import { useSearch } from 'features/search';
import { useTranslation } from 'react-i18next';

import { ScrollableFlex, StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';

import { ForkliftsPageHeader } from './headers';

export const ForkliftsPage: React.FC = () => {
    const filteringConfig = useForkliftFiltering();
    const { paginationConfig, sortingConfig } = useSearch<ForkliftsSortVariant>(
        {
            filteringConfig,
        },
    );

    const { t } = useTranslation();
    const ns = 'forklift.page.root';

    return (
        <StretchedFlex vertical byWidth gap="large" style={{ padding: 24 }}>
            <DocumentTitle path={[t(`${ns}.title`)]} />
            <ForkliftsPageHeader />
            <ScrollableFlex
                vertical
                style={{
                    height: '100%',
                }}
                gap="large"
            >
                <ForkliftsFilter filteringConfig={filteringConfig} />
                <ForkliftsTable
                    filteringConfig={filteringConfig}
                    paginationConfig={paginationConfig}
                    sortingConfig={sortingConfig}
                />
            </ScrollableFlex>
        </StretchedFlex>
    );
};
