import React from 'react';

import { ContractFilteringConfig } from 'features/domain/contract';

import { EntityFilter } from 'components/forms';

import { useContractFilterFormItems } from './useContractFilterFormItems';

interface ContractsFilterProps {
    filteringConfig?: ContractFilteringConfig;
}

export const ContractFilter: React.FC<ContractsFilterProps> = ({
    filteringConfig,
}) => {
    const ns = 'contract:filter';
    const formItemsProps = useContractFilterFormItems({ ns });
    return (
        <EntityFilter
            ns={ns}
            filteringConfig={filteringConfig}
            formItemsProps={formItemsProps}
        />
    );
};
