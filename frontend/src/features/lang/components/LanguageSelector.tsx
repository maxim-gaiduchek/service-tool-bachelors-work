import React from 'react';

import { Select, SelectProps } from 'antd';

import {
    APP_LANGS,
    Lang,
    LangBadge,
    LangFlag,
    useLanguageConfig,
} from 'features/lang';

interface LanguageSelectorProps {
    showFullLabel?: boolean;
}

export const LanguageSelector: React.FC<LanguageSelectorProps> = ({
    showFullLabel = true,
}) => {
    const { lang, setLanguage } = useLanguageConfig();

    const options: SelectProps['options'] = APP_LANGS.map((l) => ({
        value: l,
    }));

    const labelRender: SelectProps['labelRender'] = ({ value }) =>
        showFullLabel ? (
            <LangBadge lang={value as Lang} native />
        ) : (
            <LangFlag lang={value as Lang} />
        );

    const optionRender: SelectProps['optionRender'] = ({ value }) => (
        <LangBadge lang={value as Lang} native />
    );

    return (
        <Select<Lang>
            value={lang}
            onChange={setLanguage}
            options={options}
            labelRender={labelRender}
            optionRender={optionRender}
            popupMatchSelectWidth={false}
        />
    );
};
