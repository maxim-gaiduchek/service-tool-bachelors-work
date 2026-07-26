import { NotificationInstance } from 'antd/es/notification/interface';
import { ServiceRequestBadge } from 'features/domain/service-request';
import {
    ServiceRequestStatusBadge,
    ServiceRequestStatusDto,
    ServiceRequestStatusGroup,
} from 'features/domain/service-request-status';
import { Trans } from 'react-i18next';

import { ErrorDto, ErrorParamDto } from './interface';

type ErrorHandler = (
    error: ErrorDto,
    notification: NotificationInstance,
) => void;

const getSortedParams = (error: ErrorDto): ErrorParamDto[] =>
    [...(error.params ?? [])].sort((a, b) => a.index - b.index);

const getParamByIndex = (
    error: ErrorDto,
    index: number,
): ErrorParamDto | undefined =>
    getSortedParams(error).find((param) => param.index === index);

const getParamId = (param?: ErrorParamDto): number | undefined => {
    if (!param || !('id' in param)) {
        return undefined;
    }
    return param.id as number | undefined;
};

const getParamValue = (param?: ErrorParamDto): string | undefined => {
    if (!param || !('value' in param)) {
        return undefined;
    }
    return param.value as string | undefined;
};

// TODO fix
const getServiceRequestStatus = (
    param?: ErrorParamDto,
    statusGroup?: ServiceRequestStatusGroup,
): ServiceRequestStatusDto | undefined => {
    if (!param || !('id' in param) || !('names' in param)) {
        return undefined;
    }
    return {
        id: param.id as number,
        names: param.names,
        statusGroup: statusGroup ?? 'UNDEFINED',
        deleted: 'deleted' in param ? Boolean(param.deleted) : false,
        defaultFlag: false,
        emergencyFlag: false,
    } as ServiceRequestStatusDto;
};

const codeHandlers: Record<string, ErrorHandler> = {
    'ROOT-SREQ-002': (error, notification) => {
        const requestParam = getParamByIndex(error, 0);
        const currentStatusGroupParam = getParamByIndex(error, 1);
        const currentStatusParam = getParamByIndex(error, 2);

        const requestId = getParamId(requestParam);
        const currentStatusGroup = getParamValue(currentStatusGroupParam) as
            | ServiceRequestStatusGroup
            | undefined;

        const currentStatus = getServiceRequestStatus(
            currentStatusParam,
            currentStatusGroup,
        );

        notification.error({
            title: (
                <Trans
                    i18nKey="errors.ROOT-SREQ-002"
                    components={{
                        request: <ServiceRequestBadge requestId={requestId!} />,
                        statusGroupSuccess: (
                            <ServiceRequestStatusBadge statusGroup="SUCCESSFUL" />
                        ),
                        statusGroupCanceled: (
                            <ServiceRequestStatusBadge statusGroup="CANCELED" />
                        ),
                        currentStatus: (
                            <ServiceRequestStatusBadge status={currentStatus} />
                        ),
                        currentStatusGroup: (
                            <ServiceRequestStatusBadge
                                statusGroup={currentStatusGroup}
                            />
                        ),
                    }}
                />
            ),
        });
    },
};

export const showMappedError = (
    error: ErrorDto,
    notification: NotificationInstance,
): boolean => {
    const handler = codeHandlers[error.code];
    if (!handler) {
        return false;
    }
    handler(error, notification);
    return true;
};
