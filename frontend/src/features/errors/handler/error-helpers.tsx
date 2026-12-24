import React, { type ReactElement } from 'react';

import dayjs from 'features/dates';
import {
    type ErrorContext,
    type ErrorField,
    type ErrorFieldName,
} from 'features/errors/config';
import { type BaseEntityWithNamesErrorParamDto } from 'features/errors/interface';
import { LangBadge, type TranslationMap } from 'features/lang';

import { translateError } from './error-translation';

type ErrorFieldNameResolver =
    | ErrorFieldName
    | ((context: ErrorContext) => ErrorFieldName);

export const errorIdValues = ({ value }: ErrorContext) => ({ id: value(0) });

export const errorNameValues = ({ value }: ErrorContext) => ({
    name: value(0),
});

export const errorTranslatedNameValues = ({ value }: ErrorContext) => ({
    name: value(0),
});

export const errorTranslatedNameComponents = ({ value }: ErrorContext) => {
    const lang = value(1);
    return {
        language: lang ? <LangBadge lang={String(lang)} /> : <span />,
    };
};

export const formatErrorDate = (date?: string) =>
    date ? dayjs(date, 'YYYY-MM-DD').format('L') : undefined;

export const alreadyExistsErrorFields =
    (name: ErrorFieldNameResolver) =>
    (context: ErrorContext): ErrorField[] => [
        {
            name: typeof name === 'function' ? name(context) : name,
            errors: [translateError('errorHandler.alreadyExists')],
        },
    ];

export const renderErrorParam = <T,>(
    param: T | undefined,
    render: (value: T) => ReactElement,
): ReactElement => (param ? render(param) : <span />);

export const toNamedParam = <T extends BaseEntityWithNamesErrorParamDto>(
    param?: T,
): (T & { names: TranslationMap }) | undefined =>
    param?.names ? { ...param, names: param.names } : undefined;
