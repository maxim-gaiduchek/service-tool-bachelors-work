import type { NotificationInstance } from 'antd/es/notification/interface';
import axios from 'axios';

import {
    type ErrorDto,
    type ErrorParamDto,
    isBaseEntityErrorParam,
    isErrorDto,
    isObjectErrorParam,
} from './interface';
import { showMappedError } from './mapped-error-handler';

const ERROR_PARAM_DESCRIPTION_DELIMITER = '{}';
const WITH_ID = 'with id ';

const getReplacement = (params: ErrorParamDto[], index: number): string => {
    if (params.length <= index) {
        return ERROR_PARAM_DESCRIPTION_DELIMITER;
    }
    const param = params[index];
    if (isBaseEntityErrorParam(param)) {
        return WITH_ID + param.id;
    }
    if (isObjectErrorParam(param)) {
        return param.value;
    }
    return ERROR_PARAM_DESCRIPTION_DELIMITER;
};

const mapErrorToErrorDescription = (
    description: string,
    params: ErrorParamDto[] = [],
): string => {
    if (!description || params.length === 0) {
        return description;
    }
    const parsableDescription = ` ${description} `;
    const parts = parsableDescription.split(ERROR_PARAM_DESCRIPTION_DELIMITER);
    if (parts.length <= 1) {
        return description;
    }
    const sortedParams = [...params].sort((a, b) => a.index - b.index);
    let result = parts[0];
    for (let i = 1; i < parts.length; i += 1) {
        result += getReplacement(sortedParams, i - 1);
        result += parts[i];
    }
    return result.substring(1, result.length - 1);
};

export const handleError = (
    error: Error,
    notification: NotificationInstance,
) => {
    if (!axios.isAxiosError<ErrorDto>(error)) {
        console.error('Unexpected error');
        console.error(error);
        return;
    }
    if (error.code === 'ERR_NETWORK') {
        console.error('Connection error');
        console.error(error);
        notification.error({
            description: 'Connection error',
        });
        return;
    }
    const data = error.response?.data;
    if (!isErrorDto(data)) {
        console.error('Unexpected axios error');
        console.error(error);
        return;
    }
    const { description, params } = data;
    if (showMappedError(data, notification)) {
        return;
    }
    const errorDescription = mapErrorToErrorDescription(description, params);
    notification.error({
        description: errorDescription,
    });
};
