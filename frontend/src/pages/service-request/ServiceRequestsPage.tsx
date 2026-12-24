import React from 'react';

import { useTranslation } from 'react-i18next';

import { ScrollableFlex, StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';
import { ServiceRequestsPageHeader } from 'pages/service-request/headers';

import { useSearch } from 'features/search';

import {
    ServiceRequestsFilter,
    ServiceRequestsSortVariant,
    ServiceRequestsTable,
    useServiceRequestsFiltering,
} from 'features/domain/service-request';

export const ServiceRequestsPage: React.FC = () => {
    const filteringConfig = useServiceRequestsFiltering();
    const { paginationConfig, sortingConfig } =
        useSearch<ServiceRequestsSortVariant>({
            filteringConfig,
        });

    const { t } = useTranslation('serviceRequest', { keyPrefix: 'page.root' });

    return (
        <StretchedFlex byWidth byHeight vertical>
            <DocumentTitle path={[t('header.title')]} />
            <ServiceRequestsPageHeader />
            <ScrollableFlex
                vertical
                style={{
                    height: '100%',
                }}
                gap="large"
            >
                <ServiceRequestsFilter filteringConfig={filteringConfig} />
                <ServiceRequestsTable
                    filteringConfig={filteringConfig}
                    paginationConfig={paginationConfig}
                    sortingConfig={sortingConfig}
                />
            </ScrollableFlex>
        </StretchedFlex>
    );
};
