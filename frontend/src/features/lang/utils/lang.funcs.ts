import { isObject, isString } from 'features/common';
import { TranslationMap } from 'features/lang';
import { Lang } from 'features/lang/config/lang.config';

export const isTranslationMap = (value: unknown): value is TranslationMap => {
    if (!isObject(value)) {
        return false;
    }
    return Object.values(value).every(isString);
};

export const fetchTranslationOrFallback = (
    map: TranslationMap | undefined,
    lang: Lang,
) => map?.[lang] ?? map?.EN;

export const compareTranslationsMaps = (
    a: TranslationMap | undefined,
    b: TranslationMap | undefined,
    lang: Lang,
) => {
    const translationA = fetchTranslationOrFallback(a, lang);
    const translationB = fetchTranslationOrFallback(b, lang);
    if (!translationA && !translationB) {
        return 0;
    }
    if (!translationA) {
        return 1;
    }
    if (!translationB) {
        return -1;
    }
    return translationA.localeCompare(translationB);
};
