import i18n from 'i18next';
import { initReactI18next } from 'react-i18next';

import cs from 'features/lang/locale/cs.json';
import en from 'features/lang/locale/en.json';
import * as csNs from 'features/lang/locale/ns/cs';
import * as enNs from 'features/lang/locale/ns/en';
import * as uaNs from 'features/lang/locale/ns/ua';
import ua from 'features/lang/locale/ua.json';

export const LANGS = ['EN', 'UA', 'CZ'] as const;

export type Lang = (typeof LANGS)[number];

export const APP_LANGS = ['EN', 'UA', 'CZ'] as Lang[];

i18n.use(initReactI18next).init({
    compatibilityJSON: 'v4',
    supportedLngs: ['en', 'uk', 'cs'],
    resources: {
        en: {
            chats: enNs.chats,
            contract: enNs.contract,
            general: enNs.general,
            serviceRequest: enNs.serviceRequest,
            default: en,
        },
        uk: {
            chats: uaNs.chats,
            contract: uaNs.contract,
            general: uaNs.general,
            serviceRequest: uaNs.serviceRequest,
            default: ua,
        },
        cs: {
            chats: csNs.chats,
            contract: csNs.contract,
            general: csNs.general,
            serviceRequest: csNs.serviceRequest,
            default: cs,
        },
    },
    defaultNS: 'default',
    fallbackLng: 'en',
    lng: 'en',
    interpolation: {
        escapeValue: false,
    },
});
