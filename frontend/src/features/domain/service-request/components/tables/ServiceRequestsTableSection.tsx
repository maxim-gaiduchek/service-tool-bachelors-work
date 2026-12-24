import React, { ReactNode } from 'react';

import { FileTextOutlined } from '@ant-design/icons';

import { SectionHeader } from 'components/text';

import { usePagination, useSorting } from 'features/search';

import {
    ServiceRequestsSearchParams,
    ServiceRequestsSortVariant,
    ServiceRequestsTable,
    useServiceRequestsFiltering,
} from 'features/domain/service-request';

interface ServiceRequestsTableSectionProps {
    title: ReactNode;
    filterParams: ServiceRequestsSearchParams;
    enableQuery?: boolean;
}

export const ServiceRequestsTableSection: React.FC<
    ServiceRequestsTableSectionProps
> = ({ title, filterParams, enableQuery = true }) => {
    const filteringConfig = useServiceRequestsFiltering({
        params: filterParams,
    });
    const paginationConfig = usePagination();
    const sortingConfig = useSorting<ServiceRequestsSortVariant>();

    return (
        <div>
            <SectionHeader title={title} icon={<FileTextOutlined />} />
            <ServiceRequestsTable
                filteringConfig={filteringConfig}
                paginationConfig={paginationConfig}
                sortingConfig={sortingConfig}
                enableQuery={enableQuery}
            />
        </div>
    );
};
