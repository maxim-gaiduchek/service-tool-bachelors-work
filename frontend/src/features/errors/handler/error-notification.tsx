import React, { type ReactNode } from 'react';

import type { ArgsProps } from 'antd/es/notification/interface';
import { Trans } from 'react-i18next';

import {
    type ErrorConfig,
    type ErrorContext,
    ErrorDeveloperDetails,
    type ErrorHandlingOptions,
    type ErrorParamDto,
    type ErrorText,
    type ErrorTextComponents,
    type ErrorTextValues,
    isObjectErrorParam,
} from 'features/errors';

import {
    ERRORS_NS,
    hasErrorTranslation,
    translateError,
} from './error-translation';

const UNKNOWN_ERROR_KEY = 'errorHandler.unknown';

interface ErrorTextRenderOptions {
    context: ErrorContext;
    values?: ErrorTextValues;
    components?: ErrorTextComponents;
}

interface ResolvedDescription {
    text: ErrorText;
    fallback: boolean;
}

const buildParamValues = (params: ErrorParamDto[]): ErrorTextValues =>
    Object.fromEntries(
        params.map((param) => [
            `p${param.index}`,
            isObjectErrorParam(param) ? param.value : param,
        ]),
    );

const renderErrorText = (
    text: ErrorText,
    { context, values, components }: ErrorTextRenderOptions,
): ReactNode => {
    if (typeof text === 'function') {
        return text(context);
    }
    return (
        <Trans
            ns={ERRORS_NS}
            i18nKey={text}
            values={values}
            components={components}
        />
    );
};

const resolveDescription = (
    context: ErrorContext,
    config?: ErrorConfig,
): ResolvedDescription => {
    const description = config?.description ?? context.code;
    if (typeof description !== 'string' || hasErrorTranslation(description)) {
        return { text: description, fallback: false };
    }
    const statusKey = `errorHandler.status.${context.status}`;
    return {
        text: hasErrorTranslation(statusKey) ? statusKey : UNKNOWN_ERROR_KEY,
        fallback: true,
    };
};

export const buildErrorNotification = (
    context: ErrorContext,
    config?: ErrorConfig,
    options: ErrorHandlingOptions = {},
): ArgsProps => {
    const renderOptions: ErrorTextRenderOptions = {
        context,
        values: {
            ...buildParamValues(context.params),
            ...config?.values?.(context),
        },
        components: config?.components?.(context),
    };
    const titleText = config?.title ?? options.title;
    const title = titleText && renderErrorText(titleText, renderOptions);
    const { text, fallback } = resolveDescription(context, config);
    const { error } = context;
    const description = (
        <>
            {renderErrorText(text, renderOptions)}
            {fallback && import.meta.env.DEV && (
                <ErrorDeveloperDetails
                    code={error.code}
                    description={
                        error.developerDescription ?? error.description
                    }
                />
            )}
        </>
    );
    return {
        key: context.code,
        title: title ?? description,
        description: title ? description : undefined,
    };
};

export const buildConnectionErrorNotification = (): ArgsProps => ({
    key: 'ERR_NETWORK',
    title: translateError('errorHandler.connectionError'),
});
