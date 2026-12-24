import React from 'react';

import { isIdDto } from 'features/common';
import dayjs from 'features/dates';

import { HistoryTableProps } from 'features/domain/history';
import { ServiceRequestDto } from 'features/domain/service-request/dto';
import {
    ServiceRequestStatusBadge,
    useServiceRequestStatusesQuery,
} from 'features/domain/service-request-status';
import {
    ServiceRequestTypeBadge,
    useServiceRequestTypesQuery,
} from 'features/domain/service-request-type';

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
                fieldName: 'preferredExecutionDate',
                renderValue: (value) => {
                    if (typeof value !== 'string' || !value) {
                        return '-';
                    }
                    return dayjs(value, 'YYYY-MM-DD').format('L');
                },
            },
            {
                fieldName: 'preferredExecutionTime',
                renderValue: (value) => {
                    if (typeof value !== 'string' || !value) {
                        return '-';
                    }
                    return dayjs(value, ['HH:mm:ss', 'HH:mm']).format('LT');
                },
            },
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
