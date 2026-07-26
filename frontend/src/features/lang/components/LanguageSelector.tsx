import { Select, SelectProps, Space } from 'antd';
import {
    APP_LANGS,
    Lang,
    LANG_LABEL,
    langToCountry,
    useLanguageConfig,
} from 'features/lang';
import ReactCountryFlag from 'react-country-flag';

export const LanguageSelector = () => {
    const { lang, setLanguage } = useLanguageConfig();
    const options: SelectProps['options'] = APP_LANGS.map((l) => ({
        value: l,
        label: (
            <Space align="center">
                <ReactCountryFlag
                    countryCode={langToCountry[l]}
                    svg
                    style={{ width: '1.2em', height: '1.2em' }}
                />
                {LANG_LABEL[l]}
            </Space>
        ),
    }));
    return (
        <Select<Lang>
            value={lang}
            onChange={setLanguage}
            style={{ width: 160 }}
            options={options}
        />
    );
};
