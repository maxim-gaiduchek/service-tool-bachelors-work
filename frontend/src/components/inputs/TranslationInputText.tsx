import React from 'react';

import { Alert, Form, Input, Space, Typography } from 'antd';
import { useTranslation } from 'react-i18next';

import { APP_LANGS, Lang, LangBadge } from 'features/lang';

import styles from './TranslationInput.module.scss';

interface TranslationInputTextProps {
    name: string;
    ns: string;
    fieldKey: string;
    label?: React.ReactNode;
    prefix?: React.ReactNode;
    requiredLanguages?: Lang[];
    maxLength?: number;
    showFallbackWarning?: boolean;
}

export const TranslationInputText: React.FC<TranslationInputTextProps> = ({
    name,
    ns,
    fieldKey,
    label,
    prefix,
    requiredLanguages = ['EN'],
    maxLength = 255,
    showFallbackWarning = true,
}) => {
    const { t } = useTranslation();
    const { t: tCommon } = useTranslation('common', {
        keyPrefix: 'input.translation.text.warning',
    });
    return (
        <Space vertical size="middle" style={{ width: '100%' }}>
            {label && <Typography.Text strong>{label}</Typography.Text>}
            {showFallbackWarning && (
                <Alert
                    type="warning"
                    showIcon
                    title={tCommon('title')}
                    description={tCommon('description')}
                />
            )}
            <Space vertical size="middle" style={{ width: '100%' }}>
                {APP_LANGS.map((lang) => (
                    <Form.Item
                        key={`translation-input-${lang}`}
                        label={
                            <span>
                                {t(`${ns}.fields.${fieldKey}.label`)}
                                <LangBadge
                                    lang={lang}
                                    className={styles.langBadge}
                                />
                            </span>
                        }
                        name={[name, lang]}
                        rules={[
                            ...(requiredLanguages.includes(lang)
                                ? [
                                      {
                                          required: true,
                                          message: t(
                                              `${ns}.fields.${fieldKey}.validation.required`,
                                          ),
                                      },
                                  ]
                                : []),
                            {
                                max: maxLength,
                                message: t(
                                    `${ns}.fields.${fieldKey}.validation.max`,
                                    {
                                        max: maxLength,
                                    },
                                ),
                            },
                        ]}
                    >
                        <Input
                            prefix={prefix}
                            placeholder={t(
                                `${ns}.fields.${fieldKey}.placeholder`,
                            )}
                            type="text"
                            showCount
                            maxLength={maxLength}
                        />
                    </Form.Item>
                ))}
            </Space>
        </Space>
    );
};
