import React from 'react';

import { EntityFilter } from 'components/forms';

import { useCompanyFilterFormItems } from './useCompanyFilterFormItems';
import { CompaniesFilteringConfig } from 'features/domain/company';

interface CompaniesFilterProps {
    filteringConfig?: CompaniesFilteringConfig;
}

export const CompaniesFilter: React.FC<CompaniesFilterProps> = ({
    filteringConfig,
}) => {
    const ns = 'company.filter';
    const companyFilterFormItems = useCompanyFilterFormItems({ ns });
    return (
        <EntityFilter
            ns={ns}
            filteringConfig={filteringConfig}
            formItemsProps={companyFilterFormItems}
        />
    );
};
