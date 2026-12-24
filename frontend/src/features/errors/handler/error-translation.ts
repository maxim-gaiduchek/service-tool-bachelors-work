import i18n from 'i18next';

export const ERRORS_NS = 'errors';

export const hasErrorTranslation = (key: string) =>
    i18n.exists(key, { ns: ERRORS_NS });

export const translateError = (
    key: string,
    values?: Record<string, unknown>,
): string => i18n.t(key, { ...values, ns: ERRORS_NS });
