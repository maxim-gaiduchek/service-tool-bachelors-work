import cs from 'features/lang/locale/cs.json';
import en from 'features/lang/locale/en.json';
import ua from 'features/lang/locale/ua.json';
import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';

export const LANGS = ['EN', 'UA', 'CZ'] as const;

export type Lang = (typeof LANGS)[number];

export const APP_LANGS = ['EN', 'UA', 'CZ'] as Lang[];

i18n.use(initReactI18next).init({
    compatibilityJSON: 'v4',
    resources: {
        en: { translation: en },
        ua: { translation: ua },
        cs: { translation: cs },
    },
    fallbackLng: 'en',
    lng: 'en',
    interpolation: {
        escapeValue: false,
    },
});
