import React from 'react';

import { Alert, Form, Input, Space, Typography } from 'antd';
import { APP_LANGS, Lang, LANG_LABEL } from 'features/lang';
import { useTranslation } from 'react-i18next';

interface TranslationInputTextAreaProps {
    name: string;
    ns: string;
    fieldKey: string;
    label?: React.ReactNode;
    requiredLanguages?: Lang[];
    rows?: number;
    maxLength?: number;
    showFallbackWarning?: boolean;
}

export const TranslationInputTextArea: React.FC<
    TranslationInputTextAreaProps
> = ({
    name,
    ns,
    fieldKey,
    label,
    requiredLanguages,
    rows = 4,
    maxLength = 1023,
    showFallbackWarning = true,
}) => {
    const { t } = useTranslation();
    return (
        <Space vertical size="middle" style={{ width: '100%' }}>
            {label && <Typography.Text strong>{label}</Typography.Text>}
            {showFallbackWarning && (
                <Alert
                    type="warning"
                    showIcon
                    title={t('input.translation.textArea.warning.title')}
                    description={t(
                        'input.translation.textArea.warning.description',
                    )}
                />
            )}
            <Space vertical size="middle" style={{ width: '100%' }}>
                {APP_LANGS.map((lang) => (
                    <Form.Item
                        key={`translation-input-${lang}`}
                        label={`${t(`${ns}.fields.${fieldKey}.label`)} (${lang})`}
                        name={[name, lang]}
                        rules={[
                            ...(requiredLanguages?.includes(lang)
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
                        <Input.TextArea
                            rows={rows}
                            placeholder={t(
                                `${ns}.fields.${fieldKey}.placeholder`,
                                {
                                    lang: LANG_LABEL[lang],
                                },
                            )}
                            showCount
                            maxLength={maxLength}
                        />
                    </Form.Item>
                ))}
            </Space>
        </Space>
    );
};
