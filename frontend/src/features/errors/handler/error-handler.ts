import type { NotificationInstance } from 'antd/es/notification/interface';
import axios, { HttpStatusCode } from 'axios';

import {
    type ErrorBehaviour,
    type ErrorHandlingOptions,
    findErrorConfig,
} from 'features/errors/config';
import { type ErrorDto, isErrorDto } from 'features/errors/interface';

import { buildErrorContext } from './error-context';
import { isRequestError, parseStatusCode, toErrorDto } from './error-dto';
import {
    buildConnectionErrorNotification,
    buildErrorNotification,
} from './error-notification';

const DEFAULT_ERROR_BEHAVIOUR: ErrorBehaviour = {
    notify: true,
    log: false,
    rethrow: true,
};

const SKIPPED_ERROR_BEHAVIOUR: ErrorBehaviour = {
    notify: false,
    log: false,
    rethrow: true,
};

interface ErrorDtoHandlingOptions extends ErrorHandlingOptions {
    status?: number;
}

export const processError = (
    error: unknown,
    notification: NotificationInstance,
    options: ErrorHandlingOptions = {},
): ErrorBehaviour => {
    if (!isRequestError(error)) {
        console.error('Unexpected error', error);
        return DEFAULT_ERROR_BEHAVIOUR;
    }
    if (axios.isCancel(error)) {
        return SKIPPED_ERROR_BEHAVIOUR;
    }
    if (error.code === 'ERR_NETWORK') {
        console.error('Connection error', error);
        notification.error(buildConnectionErrorNotification());
        return DEFAULT_ERROR_BEHAVIOUR;
    }
    const status = error.response?.status;
    if (status === HttpStatusCode.Unauthorized) {
        return SKIPPED_ERROR_BEHAVIOUR;
    }
    if (!isErrorDto(error.response?.data)) {
        console.error('Unexpected axios error', error);
    }
    return processErrorDto(toErrorDto(error), notification, {
        ...options,
        status,
    });
};

export const processErrorDto = (
    errorDto: ErrorDto,
    notification: NotificationInstance,
    { status, ...options }: ErrorDtoHandlingOptions = {},
): ErrorBehaviour => {
    const config = findErrorConfig(errorDto.code);
    const behaviour: ErrorBehaviour = {
        notify: config?.notify ?? DEFAULT_ERROR_BEHAVIOUR.notify,
        log: config?.log ?? DEFAULT_ERROR_BEHAVIOUR.log,
        rethrow: config?.rethrow ?? DEFAULT_ERROR_BEHAVIOUR.rethrow,
    };
    if (behaviour.log) {
        console.error(errorDto);
    }
    if (behaviour.notify) {
        const context = buildErrorContext(
            errorDto,
            status ?? parseStatusCode(errorDto.statusCode),
        );
        notification.error(buildErrorNotification(context, config, options));
    }
    return behaviour;
};

export const handleError = (
    error: unknown,
    notification: NotificationInstance,
    options?: ErrorHandlingOptions,
) => {
    const { rethrow } = processError(error, notification, options);
    if (rethrow) {
        throw error;
    }
};

export const ignoreRequestError = (error: unknown) => {
    if (!isRequestError(error)) {
        throw error;
    }
};
