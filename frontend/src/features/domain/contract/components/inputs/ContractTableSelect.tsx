import React from 'react';

import { EnvironmentOutlined } from '@ant-design/icons';

import {
    EntityTableSelect,
    EntityTableSelectMultipleProps,
    EntityTableSelectProps,
    EntityTableSelectSingleProps,
} from 'components/inputs';

import { UseEntitiesQueryByIds } from 'features/api';

import {
    ContractBadge,
    ContractDto,
    isContractDto,
    useContractsQuery,
    useContractTableSelectModal,
} from 'features/domain/contract/index';

export type ContractTableSelectProps = Omit<
    EntityTableSelectProps<ContractDto>,
    | 'isEntity'
    | 'getEntityLabel'
    | 'useEntityTableSelectModal'
    | 'useEntitiesQueryByIds'
    | 'prefix'
>;

const useContractEntitiesQueryByIds: UseEntitiesQueryByIds<ContractDto> = (
    ids,
    enabled,
) => {
    const { data: contractsPage, isLoading } = useContractsQuery(
        {
            ids,
            pageSize: ids.length,
        },
        enabled,
    );
    return {
        data: contractsPage?.contracts ?? [],
        isLoading,
    };
};

export const ContractTableSelect: React.FC<ContractTableSelectProps> = ({
    multiple,
    value,
    onChange,
    ...props
}) => {
    const selectProps = multiple
        ? ({
              ...props,
              multiple: true,
              value: value as EntityTableSelectMultipleProps<ContractDto>['value'],
              onChange:
                  onChange as EntityTableSelectMultipleProps<ContractDto>['onChange'],
          } as EntityTableSelectMultipleProps<ContractDto>)
        : ({
              ...props,
              multiple: false,
              value: value as EntityTableSelectSingleProps<ContractDto>['value'],
              onChange:
                  onChange as EntityTableSelectSingleProps<ContractDto>['onChange'],
          } as EntityTableSelectSingleProps<ContractDto>);

    const renderLabel = (contract: ContractDto) => (
        <ContractBadge contract={contract} />
    );

    return (
        <EntityTableSelect<ContractDto>
            {...selectProps}
            isEntity={isContractDto}
            getEntityLabel={renderLabel}
            useEntityTableSelectModal={useContractTableSelectModal}
            useEntitiesQueryByIds={useContractEntitiesQueryByIds}
            prefix={<EnvironmentOutlined />}
        />
    );
};
