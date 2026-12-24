import React from 'react';

import { ToolOutlined } from '@ant-design/icons';
import { useTranslation } from 'react-i18next';

import {
    EntityTableSelect,
    EntityTableSelectMultipleProps,
    EntityTableSelectProps,
    EntityTableSelectSingleProps,
} from 'components/inputs';

import { UseEntitiesQueryByIds } from 'features/api';

import {
    isServiceRequestDto,
    ServiceRequestDto,
    useServiceRequestsQuery,
    useServiceRequestTableSelectModal,
} from 'features/domain/service-request';

export type ServiceRequestTableSelectProps = Omit<
    EntityTableSelectProps<ServiceRequestDto>,
    | 'isEntity'
    | 'getEntityLabel'
    | 'useEntityTableSelectModal'
    | 'useEntitiesQueryByIds'
    | 'prefix'
>;

const useServiceRequestEntitiesQueryByIds: UseEntitiesQueryByIds<
    ServiceRequestDto
> = (ids, enabled) => {
    const { data: serviceRequestsPage, isLoading } = useServiceRequestsQuery(
        {
            ids,
            pageSize: ids.length,
        },
        enabled,
    );
    return {
        data: serviceRequestsPage?.serviceRequests ?? [],
        isLoading,
    };
};

export const ServiceRequestTableSelect: React.FC<
    ServiceRequestTableSelectProps
> = ({ multiple, value, onChange, ...props }) => {
    const { t } = useTranslation('serviceRequest');

    const selectProps = multiple
        ? ({
              ...props,
              multiple: true,
              value: value as EntityTableSelectMultipleProps<ServiceRequestDto>['value'],
              onChange:
                  onChange as EntityTableSelectMultipleProps<ServiceRequestDto>['onChange'],
          } as EntityTableSelectMultipleProps<ServiceRequestDto>)
        : ({
              ...props,
              multiple: false,
              value: value as EntityTableSelectSingleProps<ServiceRequestDto>['value'],
              onChange:
                  onChange as EntityTableSelectSingleProps<ServiceRequestDto>['onChange'],
          } as EntityTableSelectSingleProps<ServiceRequestDto>);

    return (
        <EntityTableSelect<ServiceRequestDto>
            {...selectProps}
            isEntity={isServiceRequestDto}
            getEntityLabel={({ id }) => t('nameWithId', { id })}
            useEntityTableSelectModal={useServiceRequestTableSelectModal}
            useEntitiesQueryByIds={useServiceRequestEntitiesQueryByIds}
            prefix={<ToolOutlined />}
        />
    );
};
