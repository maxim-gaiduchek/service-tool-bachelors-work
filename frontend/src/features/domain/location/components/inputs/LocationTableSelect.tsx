import React from 'react';

import { EnvironmentOutlined } from '@ant-design/icons';
import { UseEntitiesQueryByIds } from 'features/api';
import {
    LocationDto,
    useLocationsQuery,
    useLocationTableSelectModal,
} from 'features/domain/location';

import {
    EntityTableSelect,
    EntityTableSelectMultipleProps,
    EntityTableSelectProps,
    EntityTableSelectSingleProps,
} from 'components/inputs';
import { DeletedStatus } from 'components/text';

const isLocationDto = (value: unknown): value is LocationDto =>
    typeof value === 'object' &&
    value !== null &&
    'id' in value &&
    'name' in value;

export type LocationTableSelectProps = Omit<
    EntityTableSelectProps<LocationDto>,
    | 'isEntity'
    | 'getEntityLabel'
    | 'useEntityTableSelectModal'
    | 'useEntitiesQueryByIds'
    | 'prefix'
>;

const useLocationEntitiesQueryByIds: UseEntitiesQueryByIds<LocationDto> = (
    ids,
    enabled,
) => {
    const { data: locationsPage, isLoading } = useLocationsQuery(
        {
            ids,
            pageSize: ids.length,
        },
        enabled,
    );
    return {
        data: locationsPage?.locations ?? [],
        isLoading,
    };
};

export const LocationTableSelect: React.FC<LocationTableSelectProps> = ({
    multiple,
    value,
    onChange,
    ...props
}) => {
    const selectProps = multiple
        ? ({
              ...props,
              multiple: true,
              value: value as EntityTableSelectMultipleProps<LocationDto>['value'],
              onChange:
                  onChange as EntityTableSelectMultipleProps<LocationDto>['onChange'],
          } as EntityTableSelectMultipleProps<LocationDto>)
        : ({
              ...props,
              multiple: false,
              value: value as EntityTableSelectSingleProps<LocationDto>['value'],
              onChange:
                  onChange as EntityTableSelectSingleProps<LocationDto>['onChange'],
          } as EntityTableSelectSingleProps<LocationDto>);

    const renderLabel = ({ name, deleted }: LocationDto) => (
        <DeletedStatus deleted={deleted}>{name}</DeletedStatus>
    );

    return (
        <EntityTableSelect<LocationDto>
            {...selectProps}
            isEntity={isLocationDto}
            getEntityLabel={renderLabel}
            useEntityTableSelectModal={useLocationTableSelectModal}
            useEntitiesQueryByIds={useLocationEntitiesQueryByIds}
            prefix={<EnvironmentOutlined />}
        />
    );
};
