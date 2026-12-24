import React from 'react';

import { TruckOutlined } from '@ant-design/icons';

import {
    EntityTableSelect,
    EntityTableSelectMultipleProps,
    EntityTableSelectProps,
    EntityTableSelectSingleProps,
} from 'components/inputs';
import { DeletedStatus } from 'components/text';

import {
    isTruckDto,
    TruckDto,
    useTrucksQueryByIds,
    useTruckTableSelectModal,
} from 'features/domain/truck';
import { formatUnitTitle } from 'features/domain/unit';

export type TruckTableSelectProps = Omit<
    EntityTableSelectProps<TruckDto>,
    | 'isEntity'
    | 'getEntityLabel'
    | 'useEntityTableSelectModal'
    | 'useEntitiesQueryByIds'
    | 'prefix'
>;

export const TruckTableSelect: React.FC<TruckTableSelectProps> = ({
    multiple,
    value,
    onChange,
    ...props
}) => {
    const selectProps = multiple
        ? ({
              ...props,
              multiple: true,
              value: value as EntityTableSelectMultipleProps<TruckDto>['value'],
              onChange:
                  onChange as EntityTableSelectMultipleProps<TruckDto>['onChange'],
          } as EntityTableSelectMultipleProps<TruckDto>)
        : ({
              ...props,
              multiple: false,
              value: value as EntityTableSelectSingleProps<TruckDto>['value'],
              onChange:
                  onChange as EntityTableSelectSingleProps<TruckDto>['onChange'],
          } as EntityTableSelectSingleProps<TruckDto>);

    const renderLabel = (truck: TruckDto) => (
        <DeletedStatus deleted={truck.deleted}>
            {formatUnitTitle(truck)}
        </DeletedStatus>
    );

    return (
        <EntityTableSelect<TruckDto>
            {...selectProps}
            isEntity={isTruckDto}
            getEntityLabel={renderLabel}
            useEntityTableSelectModal={useTruckTableSelectModal}
            useEntitiesQueryByIds={useTrucksQueryByIds}
            prefix={<TruckOutlined />}
        />
    );
};
