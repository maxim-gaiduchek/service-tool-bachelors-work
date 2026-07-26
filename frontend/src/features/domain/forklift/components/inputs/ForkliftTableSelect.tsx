import React from 'react';

import { TruckOutlined } from '@ant-design/icons';
import {
    ForkliftDto,
    useForkliftsQuery,
    useForkliftTableSelectModal,
} from 'features/domain/forklift';

import {
    EntityTableSelect,
    EntityTableSelectMultipleProps,
    EntityTableSelectProps,
    EntityTableSelectSingleProps,
    UseEntitiesQueryByIds,
} from 'components/inputs';
import { DeletedStatus } from 'components/text';

const isForkliftDto = (value: unknown): value is ForkliftDto =>
    typeof value === 'object' &&
    value !== null &&
    'id' in value &&
    'serialNumber' in value;

export type ForkliftTableSelectProps = Omit<
    EntityTableSelectProps<ForkliftDto>,
    | 'isEntity'
    | 'getEntityLabel'
    | 'useEntityTableSelectModal'
    | 'useEntitiesQueryByIds'
    | 'prefix'
>;

const useForkliftEntitiesQueryByIds: UseEntitiesQueryByIds<ForkliftDto> = (
    ids,
    enabled,
) => {
    const { data: forkliftsPage, isLoading } = useForkliftsQuery(
        {
            ids,
            pageSize: ids.length,
        },
        enabled,
    );
    return {
        data: forkliftsPage?.forklifts ?? [],
        isLoading,
    };
};

export const ForkliftTableSelect: React.FC<ForkliftTableSelectProps> = ({
    multiple,
    value,
    onChange,
    ...props
}) => {
    const selectProps = multiple
        ? ({
              ...props,
              multiple: true,
              value: value as EntityTableSelectMultipleProps<ForkliftDto>['value'],
              onChange:
                  onChange as EntityTableSelectMultipleProps<ForkliftDto>['onChange'],
          } as EntityTableSelectMultipleProps<ForkliftDto>)
        : ({
              ...props,
              multiple: false,
              value: value as EntityTableSelectSingleProps<ForkliftDto>['value'],
              onChange:
                  onChange as EntityTableSelectSingleProps<ForkliftDto>['onChange'],
          } as EntityTableSelectSingleProps<ForkliftDto>);

    const renderLabel = ({ model, serialNumber, deleted }: ForkliftDto) => (
        <DeletedStatus deleted={deleted}>
            {model} #{serialNumber}
        </DeletedStatus>
    );

    return (
        <EntityTableSelect<ForkliftDto>
            {...selectProps}
            isEntity={isForkliftDto}
            getEntityLabel={renderLabel}
            useEntityTableSelectModal={useForkliftTableSelectModal}
            useEntitiesQueryByIds={useForkliftEntitiesQueryByIds}
            prefix={<TruckOutlined />}
        />
    );
};
