import React from 'react';

import { ToolOutlined } from '@ant-design/icons';
import {
    ForkliftComponentDto,
    isForkliftComponentDto,
    useForkliftComponentsQueryByIds,
    useForkliftComponentTableSelectModal,
} from 'features/domain/forklift-component';

import {
    EntityTableSelect,
    EntityTableSelectMultipleProps,
    EntityTableSelectProps,
    EntityTableSelectSingleProps,
} from 'components/inputs';
import { DeletedStatus } from 'components/text';

export type ForkliftComponentTableSelectProps = Omit<
    EntityTableSelectProps<ForkliftComponentDto>,
    | 'isEntity'
    | 'getEntityLabel'
    | 'useEntityTableSelectModal'
    | 'useEntitiesQueryByIds'
    | 'prefix'
>;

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
            useEntitiesQueryByIds={useForkliftComponentsQueryByIds}
            prefix={<ToolOutlined />}
        />
    );
};
