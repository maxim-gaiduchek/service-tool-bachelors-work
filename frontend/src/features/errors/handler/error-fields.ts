import { type FormInstance } from 'antd';

import {
    type ErrorField,
    type ErrorFieldName,
    findErrorConfig,
} from 'features/errors/config';

import { buildErrorContext } from './error-context';
import { isRequestError, toErrorDto } from './error-dto';
import { translateError } from './error-translation';

const toFieldName = (field: string): ErrorFieldName =>
    field
        .split(/[.[\]]/)
        .filter(Boolean)
        .map((part) => (/^\d+$/.test(part) ? Number(part) : part));

export const extractErrorFields = (error: unknown): ErrorField[] => {
    if (!isRequestError(error)) {
        return [];
    }
    const errorDto = toErrorDto(error);
    const config = findErrorConfig(errorDto.code);
    if (config?.fields) {
        return config.fields(
            buildErrorContext(errorDto, error.response?.status),
        );
    }
    const invalidField = translateError('errorHandler.invalidField');
    return Object.keys(errorDto.errors ?? {}).map((field) => ({
        name: toFieldName(field),
        errors: [invalidField],
    }));
};

export const applyErrorFields = <Values>(
    form: FormInstance<Values>,
    error: unknown,
): boolean => {
    const fields = extractErrorFields(error);
    if (fields.length === 0) {
        return false;
    }
    form.setFields(
        fields.map(({ name, errors }) => ({
            name: name as Parameters<
                FormInstance<Values>['setFields']
            >[0][number]['name'],
            errors,
        })),
    );
    return true;
};
