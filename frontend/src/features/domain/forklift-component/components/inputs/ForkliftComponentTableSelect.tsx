import React from 'react';

import { ToolOutlined } from '@ant-design/icons';
import {
    ForkliftComponentDto,
    useForkliftComponentsQuery,
    useForkliftComponentTableSelectModal,
} from 'features/domain/forklift-component';

import {
    EntityTableSelect,
    EntityTableSelectMultipleProps,
    EntityTableSelectProps,
    EntityTableSelectSingleProps,
    UseEntitiesQueryByIds,
} from 'components/inputs';
import { DeletedStatus } from 'components/text';

const isForkliftComponentDto = (
    value: unknown,
): value is ForkliftComponentDto =>
    typeof value === 'object' &&
    value !== null &&
    'id' in value &&
    'serialNumber' in value;

export type ForkliftComponentTableSelectProps = Omit<
    EntityTableSelectProps<ForkliftComponentDto>,
    | 'isEntity'
    | 'getEntityLabel'
    | 'useEntityTableSelectModal'
    | 'useEntitiesQueryByIds'
    | 'prefix'
>;

const useForkliftComponentEntitiesQueryByIds: UseEntitiesQueryByIds<
    ForkliftComponentDto
> = (ids, enabled) => {
    const { data: forkliftComponentsPage, isLoading } =
        useForkliftComponentsQuery(
            {
                ids,
                pageSize: ids.length,
            },
            enabled,
        );
    return {
        data: forkliftComponentsPage?.forkliftComponents ?? [],
        isLoading,
    };
};

export const ForkliftComponentTableSelect: React.FC<
    ForkliftComponentTableSelectProps
> = ({ multiple, value, onChange, ...props }) => {
    const selectProps = multiple
        ? ({
              ...props,
              multiple: true,
              value: value as EntityTableSelectMultipleProps<ForkliftComponentDto>['value'],
              onChange:
                  onChange as EntityTableSelectMultipleProps<ForkliftComponentDto>['onChange'],
          } as EntityTableSelectMultipleProps<ForkliftComponentDto>)
        : ({
              ...props,
              multiple: false,
              value: value as EntityTableSelectSingleProps<ForkliftComponentDto>['value'],
              onChange:
                  onChange as EntityTableSelectSingleProps<ForkliftComponentDto>['onChange'],
          } as EntityTableSelectSingleProps<ForkliftComponentDto>);

    const renderLabel = ({
        model,
        serialNumber,
        deleted,
    }: ForkliftComponentDto) => (
        <DeletedStatus deleted={deleted}>
            {model} #{serialNumber}
        </DeletedStatus>
    );

    return (
        <EntityTableSelect<ForkliftComponentDto>
            {...selectProps}
            isEntity={isForkliftComponentDto}
            getEntityLabel={renderLabel}
            useEntityTableSelectModal={useForkliftComponentTableSelectModal}
            useEntitiesQueryByIds={useForkliftComponentEntitiesQueryByIds}
            prefix={<ToolOutlined />}
        />
    );
};
