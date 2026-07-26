import React from 'react';

import {
    useWorkerFiltering,
    WorkersFilter,
    WorkersSortVariant,
    WorkersTable,
} from 'features/domain/worker';
import { useSearch } from 'features/search';
import { useTranslation } from 'react-i18next';

import { ScrollableFlex, StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';
import { WorkersPageHeader } from 'pages/worker/headers';

export const WorkersPage: React.FC = () => {
    const filteringConfig = useWorkerFiltering();
    const { paginationConfig, sortingConfig } = useSearch<WorkersSortVariant>({
        filteringConfig,
    });

    const { t } = useTranslation();
    const ns = 'worker.page.root';

    return (
        <StretchedFlex vertical byWidth gap="large" style={{ padding: 24 }}>
            <DocumentTitle path={[t(`${ns}.header.title`)]} />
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
