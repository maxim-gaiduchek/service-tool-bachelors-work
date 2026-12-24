import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';

import * as csNs from 'features/lang/locale/ns/cs';
import * as enNs from 'features/lang/locale/ns/en';
import * as uaNs from 'features/lang/locale/ns/ua';

export const LANGS = ['EN', 'UA', 'CZ'] as const;

export type Lang = (typeof LANGS)[number];

export const APP_LANGS = ['EN', 'UA', 'CZ'] as Lang[];

const { defaultNs: enDefault, ...enNamespaces } = enNs;
const { defaultNs: uaDefault, ...uaNamespaces } = uaNs;
const { defaultNs: csDefault, ...csNamespaces } = csNs;

i18n.use(initReactI18next).init({
    supportedLngs: ['en', 'uk', 'cs'],
    resources: {
        en: {
            ...enNamespaces,
            default: enDefault,
        },
        uk: {
            ...uaNamespaces,
            default: uaDefault,
        },
        cs: {
            ...csNamespaces,
            default: csDefault,
        },
    },
    defaultNS: 'default',
    fallbackLng: 'en',
    lng: 'en',
    interpolation: {
        escapeValue: false,
    },
});
