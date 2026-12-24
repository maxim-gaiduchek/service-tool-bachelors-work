import { type ReactElement, type ReactNode } from 'react';

import { type ErrorDto, type ErrorParamDto } from 'features/errors';

export type ErrorCode = string;

export interface ErrorContext {
    error: ErrorDto;
    code: ErrorCode;
    status?: number;
    params: ErrorParamDto[];
    param: <T extends ErrorParamDto = ErrorParamDto>(
        index: number,
    ) => T | undefined;
    value: (index: number) => string | undefined;
}

export type ErrorText = string | ((context: ErrorContext) => ReactNode);

export type ErrorTextValues = Record<string, unknown>;

export type ErrorTextComponents = Record<string, ReactElement>;

export type ErrorFieldName = string | number | (string | number)[];

export interface ErrorField {
    name: ErrorFieldName;
    errors: string[];
}

export interface ErrorBehaviour {
    notify: boolean;
    log: boolean;
    rethrow: boolean;
}

export interface ErrorConfig extends Partial<ErrorBehaviour> {
    codes: ErrorCode | ErrorCode[];
    title?: ErrorText;
    description?: ErrorText;
    values?: (context: ErrorContext) => ErrorTextValues;
    components?: (context: ErrorContext) => ErrorTextComponents;
    fields?: (context: ErrorContext) => ErrorField[];
}

export interface ErrorHandlingOptions {
    title?: ErrorText;
}
