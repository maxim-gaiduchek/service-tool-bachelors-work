import React from 'react';

import ReactCountryFlag from 'react-country-flag';
import { useTranslation } from 'react-i18next';

import { EntityBadge, EntityBadgeProps } from 'components/text/entity-badge';
import { joinClassNames } from 'utils/class-names';

import { type Lang, LANG_LABEL, LANGS, langToCountry } from 'features/lang';

import styles from './LangBadge.module.scss';

const isLang = (lang?: string): lang is Lang => LANGS.includes(lang as Lang);

interface LangFlagProps {
    lang: Lang;
}

export const LangFlag: React.FC<LangFlagProps> = ({ lang }) => (
    <span className={styles.flag}>
        <ReactCountryFlag countryCode={langToCountry[lang]} svg />
    </span>
);

interface LangBadgeProps extends Omit<EntityBadgeProps, 'icon' | 'to'> {
    lang?: string;
    native?: boolean;
}

export const LangBadge: React.FC<LangBadgeProps> = ({
    lang,
    native = false,
    className,
    ...props
}) => {
    const badgeClassName = joinClassNames(styles.badge, className);
    const { t } = useTranslation('common', { keyPrefix: 'lang' });

    if (!isLang(lang)) {
        return (
            <EntityBadge className={badgeClassName} {...props}>
                {lang}
            </EntityBadge>
        );
    }
    return (
        <EntityBadge
            icon={<LangFlag lang={lang} />}
            className={badgeClassName}
            {...props}
        >
            {native ? LANG_LABEL[lang] : t(lang)}
        </EntityBadge>
    );
};
