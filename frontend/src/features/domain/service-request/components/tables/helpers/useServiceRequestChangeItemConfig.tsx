import { isIdDto } from 'features/common';
import React from 'react';
import { HistoryTableProps } from 'features/domain/history';
import { ServiceRequestDto } from 'features/domain/service-request/dto';
import {
    ServiceRequestTypeBadge,
    useServiceRequestTypesQuery,
} from 'features/domain/service-request-type';
import {
    ServiceRequestStatusBadge,
    useServiceRequestStatusesQuery,
} from 'features/domain/service-request-status';

export const useServiceRequestChangeItemConfig =
    (): HistoryTableProps<ServiceRequestDto>['changeItemConfigs'] => {
        const { data: serviceRequestTypes } = useServiceRequestTypesQuery({
            deleted: null,
        });
        const { data: serviceRequestStatuses } = useServiceRequestStatusesQuery(
            {
                deleted: null,
            },
        );

        return [
            {
                fieldName: 'requestType',
                renderValue: (value) => {
                    if (!isIdDto(value)) {
                        return '-';
                    }
                    const requestType = serviceRequestTypes?.find(
                        (m) => m.id === value.id,
                    );
                    if (!requestType) {
                        return '-';
                    }
                    return <ServiceRequestTypeBadge type={requestType} />;
                },
            },
            {
                fieldName: 'requestStatus',
                renderValue: (value) => {
                    if (!isIdDto(value)) {
                        return '-';
                    }
                    const requestStatus = serviceRequestStatuses?.find(
                        (m) => m.id === value.id,
                    );
                    if (!requestStatus) {
                        return '-';
                    }
                    return <ServiceRequestStatusBadge status={requestStatus} />;
                },
            },
        ];
    };
