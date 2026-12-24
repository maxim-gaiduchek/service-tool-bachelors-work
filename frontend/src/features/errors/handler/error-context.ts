import {
    type ErrorContext,
    type ErrorDto,
    type ErrorParamDto,
    isObjectErrorParam,
} from 'features/errors';

export const buildErrorContext = (
    error: ErrorDto,
    status?: number,
): ErrorContext => {
    const params = [...(error.params ?? [])].sort((a, b) => a.index - b.index);

    const param = <T extends ErrorParamDto = ErrorParamDto>(index: number) =>
        params.find((errorParam) => errorParam.index === index) as
            | T
            | undefined;

    const value = (index: number) => {
        const errorParam = param(index);
        return errorParam && isObjectErrorParam(errorParam)
            ? errorParam.value
            : undefined;
    };

    return {
        error,
        code: error.code,
        status,
        params,
        param,
        value,
    };
};
