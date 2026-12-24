import React, { PropsWithChildren, useEffect, useMemo, useState } from 'react';

import { PickerLocale } from 'antd/es/date-picker/generatePicker';
import type { Locale } from 'antd/lib/locale';
import i18n from 'i18next';

import { createContext } from 'utils/create-context';

import dayjs from 'features/dates';
import { APP_LANGS, Lang } from 'features/lang/config/lang.config';
import {
    antdLocaleMap,
    antdPickerLocaleMap,
    dayjsLocaleMap,
    i18nLocaleMap,
} from 'features/lang/utils/lang.mappers';

const LS_KEY = 'app_lang';

interface UseLanguageConfigValue {
    lang: Lang;
    setLanguage: (l: Lang) => void;
    dayjsLocale: string;
    antdLocale: Locale;
    antdPickerLocale: PickerLocale;
}

const [useLanguageConfig, LangProvider] = createContext<UseLanguageConfigValue>(
    {
        contextDebugName: 'useLanguageConfig',
    },
);

export const LanguageProvider: React.FC<PropsWithChildren> = ({ children }) => {
    const [lang, setLang] = useState<Lang>(() => {
        const saved = localStorage.getItem(LS_KEY);
        return APP_LANGS.find((appLang) => appLang === saved) ?? 'EN';
    });

    const setLanguage = (l: Lang) => {
        setLang(l);
        localStorage.setItem(LS_KEY, l);
    };

    useEffect(() => {
        i18n.changeLanguage(i18nLocaleMap[lang]);
        dayjs.locale(dayjsLocaleMap[lang]);
    }, [lang]);

    const value = useMemo<UseLanguageConfigValue>(
        () => ({
            lang,
            setLanguage,
            dayjsLocale: dayjsLocaleMap[lang],
            antdLocale: antdLocaleMap[lang],
            antdPickerLocale: antdPickerLocaleMap[lang],
        }),
        [lang],
    );

    return <LangProvider value={value}>{children}</LangProvider>;
};

export { useLanguageConfig };
