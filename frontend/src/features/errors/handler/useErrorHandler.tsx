import { useMemo } from 'react';

import { useApp } from 'components/antd';

import { type ErrorHandlingOptions } from 'features/errors/config';
import { type ErrorDto } from 'features/errors/interface';

import { handleError, processError, processErrorDto } from './error-handler';

export const useErrorHandler = () => {
    const { notification } = useApp();
    return useMemo(
        () => ({
            handleError: (error: unknown, options?: ErrorHandlingOptions) =>
                handleError(error, notification, options),
            processError: (error: unknown, options?: ErrorHandlingOptions) =>
                processError(error, notification, options),
            processErrorDto: (
                errorDto: ErrorDto,
                options?: ErrorHandlingOptions,
            ) => processErrorDto(errorDto, notification, options),
        }),
        [notification],
    );
};
