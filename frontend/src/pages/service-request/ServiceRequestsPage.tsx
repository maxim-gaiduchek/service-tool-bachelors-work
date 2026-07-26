import React from 'react';

import {
    ServiceRequestsFilter,
    ServiceRequestsSortVariant,
    ServiceRequestsTable,
    useServiceRequestsFiltering,
} from 'features/domain/service-request';
import { useSearch } from 'features/search';
import { useTranslation } from 'react-i18next';

import { ScrollableFlex, StretchedFlex } from 'components/containers';
import { DocumentTitle } from 'components/meta';
import { ServiceRequestsPageHeader } from 'pages/service-request/headers';

export const ServiceRequestsPage: React.FC = () => {
    const filteringConfig = useServiceRequestsFiltering();
    const { paginationConfig, sortingConfig } =
        useSearch<ServiceRequestsSortVariant>({
            filteringConfig,
        });

    const { t } = useTranslation();
    const ns = 'serviceRequest.page.root';

    return (
        <StretchedFlex vertical byWidth gap="large" style={{ padding: 24 }}>
            <DocumentTitle path={[t(`${ns}.header.title`)]} />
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
