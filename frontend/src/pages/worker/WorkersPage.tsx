import React from 'react';

import { useTranslation } from 'react-i18next';

import { ScrollableFlex, StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';
import { WorkersPageHeader } from 'pages/worker/headers';

import { useSearch } from 'features/search';

import {
    useWorkerFiltering,
    WorkersFilter,
    WorkersSortVariant,
    WorkersTable,
} from 'features/domain/worker';

export const WorkersPage: React.FC = () => {
    const filteringConfig = useWorkerFiltering();
    const { paginationConfig, sortingConfig } = useSearch<WorkersSortVariant>({
        filteringConfig,
    });

    const { t } = useTranslation('worker', { keyPrefix: 'page.root' });

    return (
        <StretchedFlex byWidth byHeight vertical>
            <DocumentTitle path={[t('header.title')]} />
            <WorkersPageHeader />
            <ScrollableFlex
                vertical
                style={{
                    height: '100%',
                }}
                gap="large"
            >
                <WorkersFilter filteringConfig={filteringConfig} />
                <WorkersTable
                    filteringConfig={filteringConfig}
                    paginationConfig={paginationConfig}
                    sortingConfig={sortingConfig}
                />
            </ScrollableFlex>
        </StretchedFlex>
    );
};
