import axios, { type AxiosError } from 'axios';

import { type ErrorDto, isErrorDto } from 'features/errors';

export const isRequestError = (error: unknown): error is AxiosError =>
    axios.isAxiosError(error);

export const toErrorDto = (error: AxiosError): ErrorDto => {
    const data = error.response?.data;
    if (isErrorDto(data)) {
        return data;
    }
    return {
        code: `HTTP-${error.response?.status ?? error.code}`,
        description: error.message,
    };
};

export const parseStatusCode = (statusCode?: string): number | undefined => {
    const status = Number.parseInt(statusCode ?? '', 10);
    return Number.isNaN(status) ? undefined : status;
};
