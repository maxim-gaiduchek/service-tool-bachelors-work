import {
    type ErrorParamDto,
    isBaseEntityErrorParam,
    isObjectErrorParam,
} from 'features/errors';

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
        return param.value ?? ERROR_PARAM_DESCRIPTION_DELIMITER;
    }
    return ERROR_PARAM_DESCRIPTION_DELIMITER;
};

export const mapErrorToErrorDescription = (
    description: string,
    sortedParams: ErrorParamDto[] = [],
): string => {
    if (!description || sortedParams.length === 0) {
        return description;
    }
    const parsableDescription = ` ${description} `;
    const parts = parsableDescription.split(ERROR_PARAM_DESCRIPTION_DELIMITER);
    if (parts.length <= 1) {
        return description;
    }
    let result = parts[0];
    for (let i = 1; i < parts.length; i += 1) {
        result += getReplacement(sortedParams, i - 1);
        result += parts[i];
    }
    return result.substring(1, result.length - 1);
};
