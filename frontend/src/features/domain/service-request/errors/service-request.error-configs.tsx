import React from 'react';

import {
    BaseEntityErrorParamDto,
    ErrorConfig,
    errorIdValues,
    toNamedParam,
} from 'features/errors';

import {
    ServiceRequestBadge,
    ServiceRequestLink,
} from 'features/domain/service-request';
import {
    ServiceRequestStatusBadge,
    ServiceRequestStatusErrorParamDto,
    ServiceRequestStatusGroup,
} from 'features/domain/service-request-status';
import {
    UnitErrorParamBadge,
    UnitErrorParamDto,
    UnitType,
    UnitTypeBadge,
} from 'features/domain/unit';

const renderServiceRequest = (param?: BaseEntityErrorParamDto) =>
    param ? (
        <ServiceRequestLink requestId={param.id} />
    ) : (
        <ServiceRequestBadge />
    );

const renderServiceRequestStatus = (
    param?: ServiceRequestStatusErrorParamDto,
    statusGroup?: ServiceRequestStatusGroup,
) => {
    const status = toNamedParam(param);
    return status ? (
        <ServiceRequestStatusBadge
            status={{
                ...status,
                statusGroup: status.statusGroup ?? statusGroup,
            }}
        />
    ) : (
        <ServiceRequestStatusBadge statusGroup={statusGroup} />
    );
};

export const serviceRequestErrorConfigs: ErrorConfig[] = [
    {
        codes: 'ROOT-SREQ-001',
        values: errorIdValues,
    },
    {
        codes: 'ROOT-SREQ-002',
        components: ({ param, value }) => {
            const statusGroup = value(1) as ServiceRequestStatusGroup;
            return {
                request: renderServiceRequest(param(0)),
                statusGroupSuccess: (
                    <ServiceRequestStatusBadge statusGroup="SUCCESSFUL" />
                ),
                statusGroupCanceled: (
                    <ServiceRequestStatusBadge statusGroup="CANCELED" />
                ),
                currentStatus: renderServiceRequestStatus(
                    param<ServiceRequestStatusErrorParamDto>(2),
                    statusGroup,
                ),
                currentStatusGroup: (
                    <ServiceRequestStatusBadge statusGroup={statusGroup} />
                ),
            };
        },
    },
    {
        codes: 'ROOT-SREQ-003',
        components: ({ param, value }) => {
            const unitType = value(1) as UnitType | undefined;
            return {
                unit: (
                    <UnitErrorParamBadge
                        unit={param<UnitErrorParamDto>(0)}
                        unitType={unitType}
                    />
                ),
                type: unitType ? (
                    <UnitTypeBadge unitType={unitType} />
                ) : (
                    <span />
                ),
            };
        },
    },
];
