import csCZPicker from 'antd/es/date-picker/locale/cs_CZ';
import enUSPicker from 'antd/es/date-picker/locale/en_US';
import ukUAPicker from 'antd/es/date-picker/locale/uk_UA';
import csCZ from 'antd/locale/cs_CZ';
import enUS from 'antd/locale/en_US';
import ukUA from 'antd/locale/uk_UA';
import { Lang } from 'features/lang';
import cs from 'features/lang/locale/cs.json';
import en from 'features/lang/locale/en.json';
import ua from 'features/lang/locale/ua.json';

export const antdLocaleMap = {
    EN: enUS,
    UA: ukUA,
    CZ: csCZ,
} as const;

export const antdPickerLocaleMap = {
    EN: enUSPicker,
    UA: ukUAPicker,
    CZ: csCZPicker,
} as const;

export const i18nLocaleMap = {
    EN: 'en',
    UA: 'ua',
    CZ: 'cs',
} as const;

export const dayjsLocaleMap = {
    EN: 'en',
    UA: 'uk',
    CZ: 'cs',
} as const;

export const LANG_LABEL: Partial<Record<Lang, string>> = {
    EN: en.lang,
    UA: ua.lang,
    CZ: cs.lang,
};

export const langToCountry: Record<Lang, string> = {
    EN: 'GB',
    UA: 'UA',
    CZ: 'CZ',
};
